import React, { useState, useEffect, useRef } from 'react';
import { UserProfile } from '../lib/types';
import { addAuditLog } from '../lib/dataService';
import { requestDashboardLoginOtp, verifyDashboardOtp } from '../lib/supabase';
import { 
  Shield, 
  Lock, 
  KeyRound, 
  ArrowRight, 
  AlertCircle, 
  Mail, 
  RefreshCw,
  Eye,
  EyeOff,
  UserCheck,
  CheckCircle2
} from 'lucide-react';

interface LoginProps {
  onLogin: (profile: UserProfile) => void;
}

export const Login: React.FC<LoginProps> = ({ onLogin }) => {
  // Step 1: 'credentials', Step 2: 'otp'
  const [step, setStep] = useState<'credentials' | 'otp'>('credentials');
  const [email, setEmail] = useState<string>('');
  const [password, setPassword] = useState<string>('');
  const [showPassword, setShowPassword] = useState<boolean>(false);
  const [isLoading, setIsLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);

  // 8-digit OTP state (Supabase project is configured with 8-digit OTP)
  const [otpValues, setOtpValues] = useState<string[]>(['', '', '', '', '', '', '', '']);
  const [timer, setTimer] = useState<number>(60);
  const [isVerifying, setIsVerifying] = useState<boolean>(false);
  const [resendStatus, setResendStatus] = useState<string | null>(null);
  const otpInputRefs = useRef<(HTMLInputElement | null)[]>([]);

  // Countdown timer for OTP
  useEffect(() => {
    let interval: any = null;
    if (step === 'otp' && timer > 0) {
      interval = setInterval(() => setTimer(prev => prev - 1), 1000);
    }
    return () => clearInterval(interval);
  }, [step, timer]);

  const handleProceedToOtp = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!email.trim() || !password) {
      setError('Please provide your authorized departmental email and password.');
      return;
    }

    setIsLoading(true);
    setError(null);

    const res = await requestDashboardLoginOtp(email, password);
    setIsLoading(false);

    if (!res.ok) {
      setError(res.message || 'Authentication failed. Please verify credentials.');
      return;
    }

    // Success -> proceed to OTP verification screen
    setStep('otp');
    setTimer(60);
    setOtpValues(['', '', '', '', '', '', '', '']);

    addAuditLog({
      actor_email: email,
      action: 'DISPATCH_2FA_OTP',
      entity_type: 'AUTH_GATEWAY',
      entity_id: email,
      details: `Departmental 2FA OTP dispatched to registered email ${email}`
    });

    // Auto-focus first digit
    setTimeout(() => {
      otpInputRefs.current[0]?.focus();
    }, 200);
  };

  const handleOtpChange = (index: number, val: string) => {
    if (!/^\d*$/.test(val)) return;

    const newValues = [...otpValues];
    newValues[index] = val.slice(-1);
    setOtpValues(newValues);

    // Auto advance to next box
    if (val && index < 7) {
      otpInputRefs.current[index + 1]?.focus();
    }
  };

  const handleOtpKeyDown = (index: number, e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'Backspace' && !otpValues[index] && index > 0) {
      otpInputRefs.current[index - 1]?.focus();
    }
  };

  const handlePasteOtp = (e: React.ClipboardEvent) => {
    e.preventDefault();
    const pasted = e.clipboardData.getData('text').replace(/\D/g, '').slice(0, 8);
    if (!pasted) return;

    const newValues = [...otpValues];
    for (let i = 0; i < 8; i++) {
      newValues[i] = pasted[i] || '';
    }
    setOtpValues(newValues);

    const targetIdx = Math.min(pasted.length, 7);
    otpInputRefs.current[targetIdx]?.focus();
  };

  const handleResendOtp = async () => {
    if (timer > 0) return;
    setIsLoading(true);
    setError(null);
    setResendStatus(null);

    const res = await requestDashboardLoginOtp(email, password);
    setIsLoading(false);

    if (res.ok) {
      setTimer(60);
      setResendStatus('A fresh 8-digit verification code has been dispatched to your email.');
    } else {
      setError(res.message || 'Failed to resend code. Please try again.');
    }
  };

  const handleVerifyOtp = async (e?: React.FormEvent) => {
    if (e) e.preventDefault();
    const enteredOtp = otpValues.join('');

    if (enteredOtp.length < 6) {
      setError('Please enter the complete verification code.');
      return;
    }

    setIsVerifying(true);
    setError(null);

    const res = await verifyDashboardOtp(email, enteredOtp);
    setIsVerifying(false);

    if (!res.ok || !res.profile) {
      setError(res.message || 'Invalid or expired verification code.');
      return;
    }

    // Save session in localStorage with verified permissions
    localStorage.setItem('seismosafe_auth_session', JSON.stringify({
      profile: res.profile,
      authenticatedAt: new Date().toISOString(),
      verifiedVia2FA: true
    }));

    addAuditLog({
      actor_email: res.profile.email,
      action: 'DASHBOARD_LOGIN_2FA_VERIFIED',
      entity_type: 'AUTH_GATEWAY',
      entity_id: res.profile.id,
      details: `Successful 2FA OTP login. Session granted for ${res.profile.full_name} (${res.profile.role}).`
    });

    onLogin(res.profile);
  };

  return (
    <div className="min-h-screen bg-slate-950 flex flex-col justify-center items-center p-4 relative overflow-hidden font-sans">
      
      {/* Background Subtle Geometric Aesthetic */}
      <div className="absolute inset-0 opacity-20 pointer-events-none">
        <div className="absolute -top-40 -left-40 w-96 h-96 rounded-full bg-emerald-600/30 blur-3xl"></div>
        <div className="absolute -bottom-40 -right-40 w-96 h-96 rounded-full bg-teal-600/20 blur-3xl"></div>
        <div className="absolute top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[800px] h-[800px] bg-emerald-950/20 rounded-full blur-3xl"></div>
      </div>

      <div className="max-w-md w-full bg-slate-900/95 backdrop-blur-xl border border-slate-800 rounded-3xl shadow-2xl p-8 space-y-6 relative z-10">
        
        {/* Government Crest & Header */}
        <div className="text-center space-y-3">
          <div className="w-16 h-16 rounded-2xl bg-gradient-to-br from-emerald-600 to-emerald-800 flex items-center justify-center mx-auto shadow-xl shadow-emerald-950/60 border border-emerald-400/30">
            <Shield className="w-9 h-9 text-white" />
          </div>
          <div>
            <div className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-emerald-950/80 border border-emerald-500/40 text-[10px] font-bold uppercase tracking-wider text-emerald-400 mb-2">
              <span className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse"></span>
              Government of Khyber Pakhtunkhwa
            </div>
            <h1 className="text-2xl font-black text-white tracking-tight">
              SeismoSafe Portal
            </h1>
            <p className="text-xs text-slate-400 max-w-sm mx-auto mt-1">
              Authorized Personnel Executive & Engineering Command Dashboard
            </p>
          </div>
        </div>

        {error && (
          <div className="p-3.5 rounded-xl bg-rose-950/70 border border-rose-500/50 text-rose-300 text-xs flex items-center gap-2.5">
            <AlertCircle className="w-4 h-4 shrink-0 text-rose-400" />
            <span>{error}</span>
          </div>
        )}

        {resendStatus && (
          <div className="p-3.5 rounded-xl bg-emerald-950/70 border border-emerald-500/50 text-emerald-300 text-xs flex items-center gap-2.5">
            <CheckCircle2 className="w-4 h-4 shrink-0 text-emerald-400" />
            <span>{resendStatus}</span>
          </div>
        )}

        {/* STEP 1: AUTHORIZED CREDENTIALS */}
        {step === 'credentials' && (
          <form onSubmit={handleProceedToOtp} className="space-y-4">
            
            {/* Security Badge */}
            <div className="p-3 rounded-xl bg-slate-800/60 border border-slate-700/60 text-[11px] text-slate-300 flex items-center gap-2">
              <UserCheck className="w-4 h-4 text-emerald-400 shrink-0" />
              <span>Public registration is disabled. Only accounts issued by the Super Admin can sign in.</span>
            </div>

            {/* Email Field */}
            <div className="space-y-1.5">
              <label className="text-xs font-semibold text-slate-300 flex items-center gap-1.5">
                <Mail className="w-3.5 h-3.5 text-emerald-400" />
                <span>Authorized Departmental Email</span>
              </label>
              <div className="relative">
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  placeholder="officer@kp.gov.pk"
                  required
                  className="w-full px-4 py-2.5 rounded-xl bg-slate-800/80 border border-slate-700 text-white text-xs placeholder:text-slate-500 focus:outline-none focus:border-emerald-500 focus:ring-1 focus:ring-emerald-500 font-mono"
                />
              </div>
            </div>

            {/* Password Field */}
            <div className="space-y-1.5">
              <label className="text-xs font-semibold text-slate-300 flex items-center gap-1.5">
                <Lock className="w-3.5 h-3.5 text-emerald-400" />
                <span>Departmental Access Password</span>
              </label>
              <div className="relative">
                <input
                  type={showPassword ? 'text' : 'password'}
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                  placeholder="Enter your password"
                  className="w-full px-4 py-2.5 rounded-xl bg-slate-800/80 border border-slate-700 text-white text-xs placeholder:text-slate-500 focus:outline-none focus:border-emerald-500 focus:ring-1 focus:ring-emerald-500 pr-10"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword(!showPassword)}
                  className="absolute right-3 top-2.5 text-slate-400 hover:text-slate-200"
                >
                  {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                </button>
              </div>
            </div>

            {/* Submit Button */}
            <button
              type="submit"
              disabled={isLoading}
              className="w-full py-3 bg-gradient-to-r from-emerald-600 to-emerald-700 hover:from-emerald-500 hover:to-emerald-600 text-white rounded-xl font-bold text-xs tracking-wide shadow-xl shadow-emerald-950/60 flex items-center justify-center gap-2 transition-all disabled:opacity-60"
            >
              {isLoading ? (
                <span>Validating & Dispatching Security Code...</span>
              ) : (
                <>
                  <span>Verify Credentials & Request 8-Digit OTP</span>
                  <ArrowRight className="w-4 h-4" />
                </>
              )}
            </button>
          </form>
        )}

        {/* STEP 2: 8-DIGIT OTP VERIFICATION */}
        {step === 'otp' && (
          <form onSubmit={handleVerifyOtp} className="space-y-6">
            <div className="p-4 rounded-2xl bg-emerald-950/40 border border-emerald-500/30 space-y-2">
              <div className="flex items-center gap-2 text-emerald-400 text-xs font-bold">
                <KeyRound className="w-4 h-4" />
                <span>Two-Factor Security Challenge</span>
              </div>
              <p className="text-xs text-slate-300">
                An <strong>8-digit OTP code</strong> has been dispatched to:
              </p>
              <p className="font-mono text-xs font-bold text-white bg-slate-900/80 px-3 py-1.5 rounded-lg border border-slate-800">
                {email}
              </p>
            </div>

            {/* 8 Digit Input Boxes */}
            <div className="space-y-2 text-center">
              <label className="text-xs font-semibold text-slate-400 block">
                Enter 8-Digit Verification Code:
              </label>
              <div className="flex justify-center gap-1.5" onPaste={handlePasteOtp}>
                {otpValues.map((digit, index) => (
                  <input
                    key={index}
                    ref={(el) => (otpInputRefs.current[index] = el)}
                    type="text"
                    inputMode="numeric"
                    maxLength={1}
                    value={digit}
                    onChange={(e) => handleOtpChange(index, e.target.value)}
                    onKeyDown={(e) => handleOtpKeyDown(index, e)}
                    className="w-9 h-12 text-center text-lg font-mono font-bold rounded-lg bg-slate-800 border border-slate-700 text-white focus:outline-none focus:border-emerald-400 focus:ring-1 focus:ring-emerald-500 transition-all"
                  />
                ))}
              </div>
            </div>

            {/* Timer & Resend */}
            <div className="flex items-center justify-between text-xs text-slate-400 pt-1">
              <div className="flex items-center gap-1.5">
                <RefreshCw className={`w-3.5 h-3.5 ${timer > 0 ? 'animate-spin' : ''}`} />
                <span>Expires in: <strong className="text-emerald-400 font-mono">{timer}s</strong></span>
              </div>

              <button
                type="button"
                onClick={handleResendOtp}
                disabled={timer > 0 || isLoading}
                className="text-[11px] font-semibold text-emerald-400 hover:text-emerald-300 disabled:opacity-40 disabled:hover:text-emerald-400"
              >
                Resend Code
              </button>
            </div>

            {/* Verify Button */}
            <div className="space-y-2">
              <button
                type="submit"
                disabled={isVerifying || otpValues.join('').length < 6}
                className="w-full py-3 bg-gradient-to-r from-emerald-600 to-emerald-700 hover:from-emerald-500 hover:to-emerald-600 text-white rounded-xl font-bold text-xs tracking-wide shadow-xl shadow-emerald-950/60 flex items-center justify-center gap-2 transition-all disabled:opacity-50"
              >
                {isVerifying ? (
                  <span>Authenticating Government Session...</span>
                ) : (
                  <>
                    <KeyRound className="w-4 h-4" />
                    <span>Authorize & Access Dashboard</span>
                  </>
                )}
              </button>

              <button
                type="button"
                onClick={() => setStep('credentials')}
                className="w-full py-2 text-slate-400 hover:text-slate-200 text-xs font-semibold text-center"
              >
                &larr; Back to Email / Password
              </button>
            </div>
          </form>
        )}

        {/* Security Legal Footer */}
        <div className="pt-4 border-t border-slate-800/80 text-center space-y-1">
          <p className="text-[10px] text-slate-500">
            🔒 Official Government Access Portal. Unauthorized access is strictly prohibited under PECA 2016.
          </p>
          <p className="text-[10px] text-slate-600 font-mono">
            Encrypted End-to-End • TLS 1.3 • Role-Based Access Control
          </p>
        </div>

      </div>
    </div>
  );
};
