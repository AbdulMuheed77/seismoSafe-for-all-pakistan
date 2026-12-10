import React, { useState, useEffect } from 'react';
import { School, Survey, UserProfile } from './lib/types';
import { 
  DEMO_PROFILES, 
  getSchoolsWithAssessmentState, 
  getSurveys, 
  approveSurvey,
  updateSurveyPhotos
} from './lib/dataService';
import { checkSupabaseHealth, supabase } from './lib/supabase';
import { Navbar } from './components/Navbar';
import { Sidebar, PageId } from './components/Sidebar';
import { SurveyDetailModal } from './components/SurveyDetailModal';
import { Login } from './pages/Login';
import { Overview } from './pages/Overview';
import { GisMap } from './pages/GisMap';
import { SchoolRegistry } from './pages/SchoolRegistry';
import { SurveyList } from './pages/SurveyList';
import { ActionsTracker } from './pages/ActionsTracker';
import { EngineersList } from './pages/EngineersList';
import { AuditLogs } from './pages/AuditLogs';
import { UserManagement } from './pages/UserManagement';
import { Settings } from './pages/Settings';
import { Bell, CheckCircle2, X } from 'lucide-react';

export function App() {
  const [isAuthenticated, setIsAuthenticated] = useState<boolean>(() => {
    return Boolean(localStorage.getItem('seismosafe_auth_session'));
  });
  const [currentProfile, setCurrentProfile] = useState<UserProfile>(() => {
    const saved = localStorage.getItem('seismosafe_auth_session');
    if (saved) {
      try {
        const parsed = JSON.parse(saved);
        if (parsed.profile) return parsed.profile;
      } catch {}
    }
    return DEMO_PROFILES.minister;
  });
  const [currentPage, setCurrentPage] = useState<PageId>('overview');
  const [schools, setSchools] = useState<School[]>([]);
  const [surveys, setSurveys] = useState<Survey[]>([]);
  const [selectedSurvey, setSelectedSurvey] = useState<Survey | null>(null);
  const [isDetailOpen, setIsDetailOpen] = useState(false);
  const [cloudStatus, setCloudStatus] = useState({ ok: true, message: 'Checking connection...', latencyMs: 0 });
  const [loading, setLoading] = useState(true);
  const [isSimulating, setIsSimulating] = useState(false);
  const [liveToast, setLiveToast] = useState<{ title: string; subtitle: string; survey: Survey } | null>(null);

  const handleLogin = (profile: UserProfile) => {
    setCurrentProfile(profile);
    setIsAuthenticated(true);
    // If current page is not allowed for this user, fallback to first available
    if (profile.can_view_overview) setCurrentPage('overview');
    else if (profile.can_view_map) setCurrentPage('map');
    else if (profile.can_view_inventory) setCurrentPage('schools');
    else if (profile.can_view_surveys) setCurrentPage('surveys');
    else setCurrentPage('settings');
  };

  const handleLogout = () => {
    localStorage.removeItem('seismosafe_auth_session');
    setIsAuthenticated(false);
  };

  const handleUpdatePhotos = async (surveyId: number | string, newPhotosList: string) => {
    await updateSurveyPhotos(surveyId, newPhotosList);
    setSurveys(prev => prev.map(s => {
      if (String(s.id) === String(surveyId)) {
        return { ...s, photos_list: newPhotosList };
      }
      return s;
    }));
    if (selectedSurvey && String(selectedSurvey.id) === String(surveyId)) {
      setSelectedSurvey(prev => prev ? { ...prev, photos_list: newPhotosList } : null);
    }
  };

  // Play pleasant notification sound via Web Audio API (zero external assets needed)
  const playNotificationSound = () => {
    try {
      const ctx = new (window.AudioContext || (window as any).webkitAudioContext)();
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(587.33, ctx.currentTime); // D5
      osc.frequency.setValueAtTime(880, ctx.currentTime + 0.12); // A5
      gain.gain.setValueAtTime(0.15, ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.01, ctx.currentTime + 0.4);
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start();
      osc.stop(ctx.currentTime + 0.45);
    } catch {
      // Audio not permitted without user gesture, graceful fallback
    }
  };

  const loadData = async (triggerAlert?: boolean) => {
    try {
      const [schs, survs, health] = await Promise.all([
        getSchoolsWithAssessmentState(),
        getSurveys(),
        checkSupabaseHealth()
      ]);
      setSchools(schs);
      setSurveys(survs);
      setCloudStatus(health);

      if (triggerAlert && survs.length > 0) {
        const latest = survs[0];
        playNotificationSound();
        setLiveToast({
          title: '🚨 LIVE SYNC RECEIVED: ' + latest.building_name,
          subtitle: 'Audited by ' + (latest.surveyor_name || 'Field Engineer') + ' (' + latest.district + ') • Score ' + latest.final_score.toFixed(2),
          survey: latest
        });
      }
    } catch (err) {
      console.error('Failed to load portal data', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();

    // 1. Supabase WebSocket Realtime listener
    const channel = supabase
      .channel('public:surveys')
      .on('postgres_changes', { event: 'INSERT', schema: 'public', table: 'surveys' }, (payload: any) => {
        console.log('Realtime survey received from Android App!', payload);
        loadData(true);
      })
      .subscribe();

    // 2. Ultra-rapid 3-second polling fallback so mobile submissions appear instantly even on restrictive networks
    const interval = setInterval(() => {
      loadData(false);
    }, 3000);

    return () => {
      supabase.removeChannel(channel);
      clearInterval(interval);
    };
  }, []);

  const handleSelectSurvey = (s: Survey) => {
    setSelectedSurvey(s);
    setIsDetailOpen(true);
  };

  const handleSimulateMobileSync = async () => {
    setIsSimulating(true);
    try {
      await loadData(true);
    } catch (e) {
      console.error(e);
    } finally {
      setIsSimulating(false);
    }
  };

  const handleApprove = async (id: number | string, comment: string) => {
    await approveSurvey(id, comment, currentProfile.full_name);
    await loadData();
    if (selectedSurvey && selectedSurvey.id === id) {
      setSelectedSurvey({
        ...selectedSurvey,
        review_status: 'Approved',
        reviewer_comments: comment,
        reviewed_at: new Date().toISOString().replace('T', ' ').slice(0, 19)
      });
    }
  };

  const pendingCount = surveys.filter(s => s.review_status === 'Pending').length;
  const criticalCount = surveys.filter(s => s.risk_level.includes('High')).length;

  if (!isAuthenticated) {
    return <Login onLogin={handleLogin} />;
  }

  if (loading) {
    return (
      <div className="min-h-screen bg-slate-900 flex flex-col items-center justify-center p-4 text-white">
        <div className="w-12 h-12 rounded-xl bg-emerald-600 flex items-center justify-center mb-4 animate-pulse">
          <div className="w-6 h-6 border-2 border-white border-t-transparent rounded-full animate-spin" />
        </div>
        <h2 className="text-base font-bold">SeismoSafe Pakistan</h2>
        <p className="text-xs text-slate-400 mt-1">Connecting to Government of Khyber Pakhtunkhwa School Cloud...</p>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-slate-50 flex flex-col selection:bg-emerald-500 selection:text-white">
      {/* Top Government Navbar with Live 1-Click Mobile Demo */}
      <Navbar
        currentProfile={currentProfile}
        onProfileChange={setCurrentProfile}
        cloudStatus={cloudStatus}
        onSimulateMobileSync={handleSimulateMobileSync}
        isSimulating={isSimulating}
        onLogout={handleLogout}
      />

      {/* Floating Real-time Glassmorphic Alert Toast */}
      {liveToast && (
        <div className="fixed top-16 right-6 z-50 animate-bounce duration-500 max-w-md w-full bg-slate-900/95 backdrop-blur-md text-white p-4 rounded-2xl shadow-2xl border border-emerald-500 flex items-start justify-between gap-3">
          <div className="p-2 rounded-xl bg-emerald-500/20 text-emerald-400">
            <Bell className="w-5 h-5 animate-spin" />
          </div>
          <div className="flex-1 text-xs">
            <p className="font-bold text-white text-sm">{liveToast.title}</p>
            <p className="text-slate-300 mt-0.5">{liveToast.subtitle}</p>
            <div className="mt-2 flex items-center gap-2">
              <button
                onClick={() => {
                  handleSelectSurvey(liveToast.survey);
                  setLiveToast(null);
                }}
                className="px-3 py-1 rounded-lg bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-[11px]"
              >
                Inspect 360° Assessment
              </button>
              <button
                onClick={() => {
                  setCurrentPage('map');
                  setLiveToast(null);
                }}
                className="px-3 py-1 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-200 text-[11px]"
              >
                View on GIS Map
              </button>
            </div>
          </div>
          <button onClick={() => setLiveToast(null)} className="text-slate-400 hover:text-white p-1">
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      <div className="flex-1 flex overflow-hidden">
        {/* Navigation Sidebar */}
        <Sidebar
          currentPage={currentPage}
          onPageChange={setCurrentPage}
          pendingCount={pendingCount}
          criticalCount={criticalCount}
          currentProfile={currentProfile}
        />

        {/* Main Content Area */}
        <main className="flex-1 overflow-y-auto p-6">
          <div className="max-w-7xl mx-auto">
            {currentPage === 'overview' && (
              <Overview
                schools={schools}
                surveys={surveys}
                currentProfile={currentProfile}
                onSelectSurvey={handleSelectSurvey}
                onNavigateToMap={() => setCurrentPage('map')}
                onNavigateToSchools={() => setCurrentPage('schools')}
              />
            )}

            {currentPage === 'map' && (
              <GisMap
                schools={schools}
                surveys={surveys}
                onSelectSurvey={handleSelectSurvey}
                onSelectSchool={(sch) => {
                  const surv = surveys.find(s => s.emis_code === sch.emis_code);
                  if (surv) handleSelectSurvey(surv);
                }}
              />
            )}

            {currentPage === 'schools' && (
              <SchoolRegistry
                schools={schools}
                surveys={surveys}
                onSelectSchool={(sch) => {
                  const surv = surveys.find(s => s.emis_code === sch.emis_code);
                  if (surv) handleSelectSurvey(surv);
                }}
                onSelectSurvey={handleSelectSurvey}
              />
            )}

            {currentPage === 'surveys' && (
              <SurveyList
                surveys={surveys}
                onSelectSurvey={handleSelectSurvey}
              />
            )}

            {currentPage === 'actions' && (
              <ActionsTracker />
            )}

            {currentPage === 'engineers' && (
              <EngineersList />
            )}

            {currentPage === 'audit' && (
              <AuditLogs />
            )}

            {currentPage === 'users' && (
              <UserManagement currentProfile={currentProfile} />
            )}

            {currentPage === 'settings' && (
              <Settings cloudStatus={cloudStatus} />
            )}
          </div>
        </main>
      </div>

      {/* Global Survey Detail Modal */}
      <SurveyDetailModal
        survey={selectedSurvey}
        isOpen={isDetailOpen}
        onClose={() => setIsDetailOpen(false)}
        onApprove={handleApprove}
        onUpdatePhotos={handleUpdatePhotos}
      />
    </div>
  );
}

export default App;
