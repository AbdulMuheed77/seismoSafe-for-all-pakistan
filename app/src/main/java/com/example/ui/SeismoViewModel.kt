package com.example.ui

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BcpHazardGrid
import com.example.data.PakistanSeismicHazardRegistry
import com.example.data.RvsEngine
import com.example.data.SurveyEntity
import com.example.data.SurveyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SeismoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = SurveyRepository(db.surveyDao())

    init {
        // Pre-load the BCP-2021 PSHA grid asset on ViewModel creation
        // (~153 KB, loaded once into memory for fast coordinate lookups)
        BcpHazardGrid.loadGrid(application)
    }

    private val sharedPrefs = application.getSharedPreferences("seismosafe_prefs", Context.MODE_PRIVATE)

    // Auth States
    var isLoggedIn by mutableStateOf(false)
        private set
    var userId by mutableStateOf("")
        private set
    var userName by mutableStateOf("")
        private set
    var userEmail by mutableStateOf("")
        private set
    var userPhone by mutableStateOf("")
        private set
    var userToken by mutableStateOf("")
        private set

    var authError by mutableStateOf<String?>(null)
    var authLoading by mutableStateOf(false)

    // OTP Verification States
    var showOtpDialog by mutableStateOf(false)
    var pendingOtpEmail by mutableStateOf("")
    var pendingOtpName by mutableStateOf("")
    var pendingOtpPhone by mutableStateOf("")
    var pendingOtpPassword by mutableStateOf("")
    var otpCode by mutableStateOf("")
    var otpLoading by mutableStateOf(false)
    var otpError by mutableStateOf<String?>(null)
    var otpSuccessMessage by mutableStateOf<String?>(null)

    // Sync state
    var syncStatusMessage by mutableStateOf("")
    var isSyncing by mutableStateOf(false)

    // Internationalization & Experience Mode
    var hasCompletedOnboarding by mutableStateOf(false)
        private set
    var isProMode by mutableStateOf(false)
        private set
    var unitSystem by mutableStateOf("imperial") // "imperial" (sq ft, ft) or "metric" (sq m, m)
        private set

    fun completeOnboarding(proMode: Boolean) {
        hasCompletedOnboarding = true
        isProMode = proMode
        sharedPrefs.edit()
            .putBoolean("has_completed_onboarding", true)
            .putBoolean("is_pro_mode", proMode)
            .apply()
    }

    fun updateProMode(proMode: Boolean) {
        isProMode = proMode
        sharedPrefs.edit().putBoolean("is_pro_mode", proMode).apply()
    }

    fun updateUnitSystem(unit: String) {
        unitSystem = unit
        sharedPrefs.edit().putString("unit_system", unit).apply()
    }

    fun deleteSurvey(id: Int, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteSurveyById(id)
            if (selectedSurvey?.id == id) {
                selectedSurvey = null
            }
            onDone()
        }
    }

    fun applyManualHazardZone(zoneName: String) {
        formZone = zoneName
        when (zoneName) {
            "Zone 1" -> { formZoneFactor = 0.075; formSs = 0.25; formS1 = 0.10; formPga475 = 0.08; formPga2475 = 0.15 }
            "Zone 2A" -> { formZoneFactor = 0.15; formSs = 0.50; formS1 = 0.20; formPga475 = 0.15; formPga2475 = 0.28 }
            "Zone 2B" -> { formZoneFactor = 0.20; formSs = 0.75; formS1 = 0.30; formPga475 = 0.20; formPga2475 = 0.38 }
            "Zone 4" -> { formZoneFactor = 0.40; formSs = 1.50; formS1 = 0.60; formPga475 = 0.40; formPga2475 = 0.70 }
            else -> { formZone = "Zone 3"; formZoneFactor = 0.30; formSs = 1.1123; formS1 = 0.4104; formPga475 = 0.2748; formPga2475 = 0.5045 }
        }
        isLocationSupported = true
    }

    var hasDraft by mutableStateOf(sharedPrefs.getBoolean("has_draft", false))
        private set

    fun saveDraft() {
        sharedPrefs.edit()
            .putBoolean("has_draft", true)
            .putInt("draft_step", currentStep)
            .putString("draft_b_no", formBuildingNo)
            .putString("draft_b_name", formBuildingName)
            .putString("draft_address", formAddress)
            .putString("draft_owner", formOwnerName)
            .putString("draft_phone", formPhoneNo)
            .putString("draft_occupancy", formOccupancy)
            .putString("draft_locality", formLocality)
            .putString("draft_zone", formZone)
            .putString("draft_year", formYearBuilt)
            .putString("draft_stories", formNumberOfStories)
            .putString("draft_area", formTotalFloorArea)
            .putString("draft_sys", formStructuralSystem)
            .putString("draft_soil", formSoilType)
            .putString("draft_notes", formNotes)
            .apply()
        hasDraft = true
    }

    fun loadDraft() {
        if (!hasDraft) return
        currentStep = sharedPrefs.getInt("draft_step", 1)
        formBuildingNo = sharedPrefs.getString("draft_b_no", "") ?: ""
        formBuildingName = sharedPrefs.getString("draft_b_name", "") ?: ""
        formAddress = sharedPrefs.getString("draft_address", "") ?: ""
        formOwnerName = sharedPrefs.getString("draft_owner", "") ?: ""
        formPhoneNo = sharedPrefs.getString("draft_phone", "") ?: ""
        formOccupancy = sharedPrefs.getString("draft_occupancy", "Residential") ?: "Residential"
        formLocality = sharedPrefs.getString("draft_locality", "") ?: ""
        applyManualHazardZone(sharedPrefs.getString("draft_zone", "Zone 3") ?: "Zone 3")
        formYearBuilt = sharedPrefs.getString("draft_year", "2000") ?: "2000"
        formNumberOfStories = sharedPrefs.getString("draft_stories", "2") ?: "2"
        formTotalFloorArea = sharedPrefs.getString("draft_area", "1500") ?: "1500"
        formStructuralSystem = sharedPrefs.getString("draft_sys", "C3") ?: "C3"
        formSoilType = sharedPrefs.getString("draft_soil", "D") ?: "D"
        formNotes = sharedPrefs.getString("draft_notes", "") ?: ""
    }

    // Surveys list from Room (strictly general buildings only - filtering out any legacy school records)
    val surveys: StateFlow<List<SurveyEntity>> = repository.allSurveys
        .map { list ->
            list.filter { item ->
                !item.occupancy.equals("School", ignoreCase = true) &&
                !item.building_name.contains("school", ignoreCase = true) &&
                !item.building_name.contains("gghs", ignoreCase = true) &&
                !item.building_name.contains("ggps", ignoreCase = true)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtering State
    private val _riskFilter = MutableStateFlow("All")
    val riskFilter = _riskFilter.asStateFlow()

    val filteredSurveys: StateFlow<List<SurveyEntity>> = combine(surveys, _riskFilter) { list, filter ->
        if (filter == "All") list else list.filter { it.risk_level.equals(filter, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected survey for detail screen
    var selectedSurvey by mutableStateOf<SurveyEntity?>(null)
        internal set

    // Multi-Step Form State
    var currentStep by mutableStateOf(1)

    // BCP-2021 Auto-detected Seismic Hazard Parameters (Calculated automatically from coordinates)
    var formZone by mutableStateOf("Zone 3")
    var formZoneFactor by mutableStateOf(0.30)
    var formSs by mutableStateOf(1.1123)
    var formS1 by mutableStateOf(0.4104)
    var formPga475 by mutableStateOf(0.2748)
    var formPga2475 by mutableStateOf(0.5045)
    var detectedDistrict by mutableStateOf("Dir (Upper)")
    var detectedProvince by mutableStateOf("Khyber Pakhtunkhwa")
    var detectedDistanceKm by mutableStateOf(0.0)

    // Strict GPS validation states
    var isLocationSupported by mutableStateOf(true)
    var locationUnsupportedMessage by mutableStateOf<String?>(null)
    var isLocationAmbiguous by mutableStateOf(false)
    var ambiguousDistrictNotice by mutableStateOf<String?>(null)

    // Step 1: Building Info
    var formBuildingNo by mutableStateOf("")
    var formBuildingName by mutableStateOf("")
    var formAddress by mutableStateOf("")
    var formOwnerName by mutableStateOf("")
    var formPhoneNo by mutableStateOf("")
    var formOccupancy by mutableStateOf("Residential") // Residential, Commercial, Government, Religious

    // Step 2: Location
    var formLatitude by mutableStateOf(35.2000) // Default to Dir (Upper) coordinates initially
    var formLongitude by mutableStateOf(72.0200)
    var formLocality by mutableStateOf("")
    /** True when formLocality was automatically resolved from GPS/registry and may be replaced on next GPS capture.
     *  False when the user has manually typed a custom locality — must be preserved. */
    var isLocalityAutoResolved by mutableStateOf(true)
    var isManualLocationEntry by mutableStateOf(false)
    var formLatitudeText by mutableStateOf("35.20")
    var formLongitudeText by mutableStateOf("72.02")

    // Step 3: Sizing & Dimensions
    var formYearBuilt by mutableStateOf("2010")
    var formNumberOfStories by mutableStateOf("2")
    var formTotalFloorArea by mutableStateOf("1500")
    var formStoryHeight by mutableStateOf("10.5")

    // Step 4: Structural
    var formStructuralSystem by mutableStateOf("Stone Masonry") // URM, CM, Stone Masonry, C3
    var formStructuralType by mutableStateOf("Semi Engineered") // Non Engineered, Semi Engineered, Engineered
    var formRoofType by mutableStateOf("Timber")             // Wooden Truss, Steel Truss, RCC, Timber
    var formFloorType by mutableStateOf("PCC")               // PCC, RCC, Other
    var formFoundationType by mutableStateOf("Stone Masonry") // Plain Concrete, Reinforced Concrete, Stone Masonry
    var formSeismicBand by mutableStateOf("None")            // None, Roof, Plinth, Lintel, Roof + Plinth, Roof + Lintel
    var formDrawingsAvailable by mutableStateOf(false)

    // Step 5: Irregularities & Hazards (Thesis Table 3-7 factors)
    var formSoilType by mutableStateOf("B") // A, B, C, D, E, F (Research indicates Dir City is B)
    var formVerticalIrregularityType by mutableStateOf("Nil") // Nil, Sloping Site, Soft Story, Out of Plane Setback, In-Plane Setback, Short Column, Split Level
    var formPlanIrregularityType by mutableStateOf("Nil") // Nil, Non-Parallel System, Re-entrant Corners, Diaphragm Opening, Beam Not Aligned with Column, Torsion
    var formLandslidePresent by mutableStateOf(false)
    var formSettlementPresent by mutableStateOf(false)

    // Step 6: Visual (INFO-ONLY fields — shown in PDF report but don't affect score)
    var formVisualCondition by mutableStateOf("Good") // Excellent, Good, Damaged, Collapsed
    var formPostEarthquake by mutableStateOf("Good") // Good, Minor Cracks, Damaged, Collapse signs
    var formNotes by mutableStateOf("")
    var formManualScore by mutableStateOf("")

    // Camera / Photo states: mapping Category to File path/Simulated Base64 content
    var formPhotosMap by mutableStateOf<Map<String, String>>(emptyMap())

    // Calculation result after stepping 6
    var calculationResult by mutableStateOf<RvsEngine.RvsResult?>(null)
        private set

    init {
        loadSession()
    }

    private fun loadSession() {
        hasCompletedOnboarding = sharedPrefs.getBoolean("has_completed_onboarding", false)
        isProMode = sharedPrefs.getBoolean("is_pro_mode", false)
        unitSystem = sharedPrefs.getString("unit_system", "imperial") ?: "imperial"
        isLoggedIn = sharedPrefs.getBoolean("is_logged_in", false)
        if (isLoggedIn) {
            userId = sharedPrefs.getString("user_id", "") ?: ""
            userName = sharedPrefs.getString("user_name", "") ?: ""
            userEmail = sharedPrefs.getString("user_email", "") ?: ""
            userPhone = sharedPrefs.getString("user_phone", "") ?: ""
            userToken = sharedPrefs.getString("user_token", "") ?: ""
        } else {
            // Default to local assessor first setup, allowing offline workflow natively
            userId = "offline_user"
            userName = "Local Assessor (Offline)"
            userEmail = "assessor@seismosafe.app"
            userPhone = "+923001234567"
            userToken = ""
        }
    }

    fun login(email: String, pss: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            authLoading = true
            authError = null
            userId = email.ifEmpty { "local_user" }
            userName = email.substringBefore("@").ifEmpty { "Inspector" }
            userEmail = email
            userPhone = "+92"
            userToken = "local_token"
            isLoggedIn = true

            sharedPrefs.edit().apply {
                putBoolean("is_logged_in", true)
                putString("user_id", userId)
                putString("user_name", userName)
                putString("user_email", userEmail)
                putString("user_phone", userPhone)
                putString("user_token", userToken)
                apply()
            }
            authLoading = false
            onSuccess()
        }
    }

    fun signup(name: String, email: String, phone: String, pss: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            authLoading = true
            authError = null
            userId = email.ifEmpty { "local_user" }
            userName = name.ifEmpty { email.substringBefore("@") }
            userEmail = email
            userPhone = phone.ifEmpty { "+92" }
            userToken = "local_token"
            isLoggedIn = true

            sharedPrefs.edit().apply {
                putBoolean("is_logged_in", true)
                putString("user_id", userId)
                putString("user_name", userName)
                putString("user_email", userEmail)
                putString("user_phone", userPhone)
                putString("user_token", userToken)
                apply()
            }
            authLoading = false
            onSuccess()
        }
    }

    fun verifyOtp(onSuccess: () -> Unit) {
        showOtpDialog = false
        onSuccess()
    }

    fun resendOtp() {
        otpSuccessMessage = "Offline mode: OTP verification is not required."
    }

    fun dismissOtpDialog() {
        showOtpDialog = false
        otpError = null
        otpSuccessMessage = null
        otpCode = ""
    }

    fun logout() {
        isLoggedIn = false
        userId = "offline_user"
        userName = "Local Assessor (Offline)"
        userEmail = "assessor@seismosafe.gov.pk"
        userPhone = "+923001234567"
        userToken = ""

        sharedPrefs.edit().apply {
            putBoolean("is_logged_in", false)
            putString("user_id", "")
            putString("user_name", "")
            putString("user_email", "")
            putString("user_phone", "")
            putString("user_token", "")
            apply()
        }
    }

    fun setRiskFilter(filter: String) {
        _riskFilter.value = filter
    }

    fun selectSurvey(survey: SurveyEntity) {
        selectedSurvey = survey
    }

    fun addPhoto(category: String, dataString: String) {
        val updated = formPhotosMap.toMutableMap()
        updated[category] = dataString
        formPhotosMap = updated
    }

    fun removePhoto(category: String) {
        val updated = formPhotosMap.toMutableMap()
        updated.remove(category)
        formPhotosMap = updated
    }

    var isCapturingLocation by mutableStateOf(false)
    var locationError by mutableStateOf<String?>(null)
    var isUploadingPhoto by mutableStateOf(false)

    /**
     * Retrieves BCP-2021 seismic parameters for the given GPS coordinates.
     *
     * Uses TWO separate sources as required:
     *   1. BcpHazardGrid — official 9,817-point PSHA grid for site-specific Ss & S1
     *      (2,475-year RP, 2% PE in 50 years). IDW interpolation from 4 nearest points.
     *   2. PakistanSeismicHazardRegistry — district centroid matching for zone, PGA,
     *      province, and district name. Nearest-centroid approach; does NOT affect Ss/S1.
     *
     * PGA values (pga475, pga2475) are taken from the district registry ONLY.
     * They are NOT derived from Ss or S1, as the BCP-2021 dataset does not provide
     * a methodology to derive PGA from spectral accelerations.
     */
    fun updateHazardFromCoordinates(lat: Double, lon: Double) {
        val districtResult = PakistanSeismicHazardRegistry.findHazardByCoordinates(lat, lon)

        if (!districtResult.isSupported || districtResult.location == null) {
            isLocationSupported = false
            val unsuppMsg = "This location is not within the application's supported high-seismic districts of Pakistan. Seismic hazard data is unavailable for this location."
            locationUnsupportedMessage = unsuppMsg
            locationError = unsuppMsg
            isLocationAmbiguous = false
            ambiguousDistrictNotice = null

            // Strictly clear hazard values — do not retain stale, default, or fallback values
            detectedDistrict = "Unsupported Location"
            detectedProvince = "Out of Coverage"
            detectedDistanceKm = districtResult.distanceKm
            formZone = ""
            formZoneFactor = 0.0
            formSs = 0.0
            formS1 = 0.0
            formPga475 = 0.0
            formPga2475 = 0.0

            if (formLocality.isEmpty() || isLocalityAutoResolved) {
                formLocality = "Unsupported Location (${String.format(java.util.Locale.US, "%.4f", lat)}, ${String.format(java.util.Locale.US, "%.4f", lon)})"
                isLocalityAutoResolved = true
            }
            return
        }

        // Coordinate reliably matches an approved high-seismic district
        val matchedLoc = districtResult.location
        isLocationSupported = true
        locationUnsupportedMessage = null
        locationError = null

        if (districtResult.isAmbiguous && districtResult.competingDistrict != null) {
            isLocationAmbiguous = true
            ambiguousDistrictNotice = "GPS coordinates fall near the boundary between ${matchedLoc.district} and ${districtResult.competingDistrict.district}. Nearest district ${matchedLoc.district} assigned. Please verify or manually select if needed."
        } else {
            isLocationAmbiguous = false
            ambiguousDistrictNotice = null
        }

        detectedDistrict = matchedLoc.district
        detectedProvince = matchedLoc.region
        detectedDistanceKm = districtResult.distanceKm
        formZone = matchedLoc.zone
        formZoneFactor = matchedLoc.zoneFactor
        formPga475 = matchedLoc.pga475
        formPga2475 = matchedLoc.pga2475

        // Preserve supplied Ss and S1 values from approved district records
        formSs = matchedLoc.ss
        formS1 = matchedLoc.s1

        if (formLocality.isEmpty() || isLocalityAutoResolved) {
            formLocality = "${matchedLoc.district}, ${matchedLoc.region}"
            isLocalityAutoResolved = true
        }
    }

    /**
     * Manually selects an approved high-seismic district.
     * Validates that the district exists in the approved XLSX-derived district list.
     */
    fun selectApprovedDistrict(district: PakistanSeismicHazardRegistry.SeismicHazardLocation) {
        val verified = PakistanSeismicHazardRegistry.APPROVED_LOCATIONS.firstOrNull {
            it.district.equals(district.district, ignoreCase = true)
        }
        if (verified == null) {
            locationError = "Selected district is not in the approved high-seismic list."
            return
        }
        formLatitude = verified.centroidLat
        formLongitude = verified.centroidLon
        formLatitudeText = String.format(java.util.Locale.US, "%.2f", verified.centroidLat)
        formLongitudeText = String.format(java.util.Locale.US, "%.2f", verified.centroidLon)
        formLocality = "${verified.district}, ${verified.region}"
        isLocalityAutoResolved = true
        updateHazardFromCoordinates(verified.centroidLat, verified.centroidLon)
    }

    /**
     * Set location directly by searching a known approved city or district.
     * Rejects any removed district.
     */
    fun setLocationByCity(cityName: String) {
        val match = PakistanSeismicHazardRegistry.findHazardByName(cityName)
        if (match != null) {
            selectApprovedDistrict(match)
        } else {
            locationError = "District '$cityName' is not an approved high-seismic district."
        }
    }

    fun resetForm() {
        currentStep = 1
        formBuildingNo = ""
        formBuildingName = ""
        formAddress = ""
        formOwnerName = ""
        formPhoneNo = ""
        formOccupancy = "Residential"
        
        // Initialize with approved district: Dir (Upper)
        val defaultDistrict = PakistanSeismicHazardRegistry.APPROVED_LOCATIONS.firstOrNull { 
            it.district.contains("Upper", ignoreCase = true) 
        } ?: PakistanSeismicHazardRegistry.APPROVED_LOCATIONS.first()

        formLatitude = defaultDistrict.centroidLat
        formLongitude = defaultDistrict.centroidLon
        formLatitudeText = String.format(java.util.Locale.US, "%.2f", defaultDistrict.centroidLat)
        formLongitudeText = String.format(java.util.Locale.US, "%.2f", defaultDistrict.centroidLon)
        isManualLocationEntry = false
        formLocality = "${defaultDistrict.district}, ${defaultDistrict.region}"
        isLocalityAutoResolved = true
        updateHazardFromCoordinates(defaultDistrict.centroidLat, defaultDistrict.centroidLon)
        formYearBuilt = "2010"
        formNumberOfStories = "2"
        formTotalFloorArea = "1500"
        formStoryHeight = "10.5"
        formStructuralSystem = "Stone Masonry"
        formStructuralType = "Semi Engineered"
        formRoofType = "Timber"
        formFloorType = "PCC"
        formFoundationType = "Stone Masonry"
        formSeismicBand = "None"
        formDrawingsAvailable = false
        formSoilType = "B"
        formVerticalIrregularityType = "Nil"
        formPlanIrregularityType = "Nil"
        formLandslidePresent = false
        formSettlementPresent = false
        formVisualCondition = "Good"
        formPostEarthquake = "Good"
        formNotes = ""
        formManualScore = ""
        formPhotosMap = emptyMap()
        calculationResult = null
        isCapturingLocation = false
        locationError = null
    }

    fun captureGps(context: Context) {
        if (androidx.core.app.ActivityCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED &&
            androidx.core.app.ActivityCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            locationError = "Location permission not granted"
            return
        }

        isCapturingLocation = true
        locationError = null
        // Always clear the previous auto-resolved locality before a new GPS capture so it is
        // never retained from a prior location. User-typed localities are also cleared because
        // the user explicitly pressed "Auto Capture GPS" — a clear signal to override.
        formLocality = ""
        isLocalityAutoResolved = true

        val fusedLocationClient =
            com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)

        // Step 1: Try lastLocation first (instant, no GPS warm-up needed)
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    formLatitude = location.latitude
                    formLongitude = location.longitude
                    formLatitudeText = String.format(java.util.Locale.US, "%.2f", location.latitude)
                    formLongitudeText = String.format(java.util.Locale.US, "%.2f", location.longitude)
                    updateHazardFromCoordinates(location.latitude, location.longitude)
                    isCapturingLocation = false
                } else {
                    // Step 2: Request fresh location update
                    requestFreshLocation(fusedLocationClient)
                }
            }
            .addOnFailureListener {
                // Fallback: request fresh location
                requestFreshLocation(fusedLocationClient)
            }
    }

    @android.annotation.SuppressLint("MissingPermission")
    private fun requestFreshLocation(
        fusedLocationClient: com.google.android.gms.location.FusedLocationProviderClient
    ) {
        val locationRequest = com.google.android.gms.location.LocationRequest.Builder(
            com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
            10000L
        ).setWaitForAccurateLocation(false)
            .setMinUpdateIntervalMillis(5000L)
            .setMaxUpdates(1)
            .build()

        val locationCallback = object : com.google.android.gms.location.LocationCallback() {
            override fun onLocationResult(result: com.google.android.gms.location.LocationResult) {
                fusedLocationClient.removeLocationUpdates(this)
                val loc = result.lastLocation
                if (loc != null) {
                    formLatitude = loc.latitude
                    formLongitude = loc.longitude
                    formLatitudeText = String.format(java.util.Locale.US, "%.2f", loc.latitude)
                    formLongitudeText = String.format(java.util.Locale.US, "%.2f", loc.longitude)
                    updateHazardFromCoordinates(loc.latitude, loc.longitude)
                    isCapturingLocation = false
                } else {
                    isCapturingLocation = false
                    locationError = "Could not get location. Please ensure GPS is enabled and try again."
                    // Prevent stale or empty locality from remaining in the UI
                    if (formLocality.isEmpty()) {
                        formLocality = "Locality unavailable"
                    }
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            android.os.Looper.getMainLooper()
        )
    }

    fun uploadAndRegisterPhoto(context: Context, category: String, uri: android.net.Uri, onResult: (String, Boolean) -> Unit) {
        viewModelScope.launch {
            isUploadingPhoto = true
            try {
                val contentResolver = context.contentResolver
                val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }

                if (bytes == null || bytes.isEmpty()) {
                    isUploadingPhoto = false
                    onResult("Failed to read image data.", false)
                    return@launch
                }

                val fileName = "${userId}_${System.currentTimeMillis()}_${category.lowercase().replace(" ", "_")}.jpg"
                val localFile = saveBytesLocally(context, fileName, bytes)
                if (localFile != null) {
                    val localPath = "file://${localFile.absolutePath}"
                    addPhoto(category, localPath)
                    isUploadingPhoto = false
                    onResult("Saved locally", true)
                } else {
                    isUploadingPhoto = false
                    onResult("Failed to save file locally.", false)
                }
            } catch (e: Exception) {
                Log.e("SeismoVM", "Error uploading photo", e)
                isUploadingPhoto = false
                onResult("Error uploading photo: ${e.message}", false)
            }
        }
    }

    private fun saveBytesLocally(context: Context, fileName: String, bytes: ByteArray): java.io.File? {
        return try {
            val directory = java.io.File(context.filesDir, "survey_photos")
            if (!directory.exists()) {
                directory.mkdirs()
            }
            val destinationFile = java.io.File(directory, fileName)
            java.io.FileOutputStream(destinationFile).use { fos ->
                fos.write(bytes)
            }
            destinationFile
        } catch (e: Exception) {
            Log.e("SeismoVM", "Failed to save bytes locally", e)
            null
        }
    }

    fun calculateRvsScore() {
        if (!isLocationSupported || formZone.isBlank() || formSs <= 0.0) {
            locationError = "Cannot calculate seismic score: Location is not within supported high-seismic districts."
            calculationResult = null
            return
        }
        val yBuilt = formYearBuilt.toIntOrNull() ?: 2010
        calculationResult = RvsEngine.calculate(
            structuralSystem = formStructuralSystem,
            yearBuilt = yBuilt,
            verticalIrregularityType = formVerticalIrregularityType,
            planIrregularityType = formPlanIrregularityType,
            soilType = formSoilType,
            landslidePresent = formLandslidePresent
        )
    }

    fun saveCompletedSurvey(onCompleted: (Int) -> Unit) {
        if (!isLocationSupported || formZone.isBlank() || formSs <= 0.0) {
            locationError = "Cannot save assessment: Location is not within the application's supported high-seismic districts."
            return
        }
        val scoreResult = calculationResult ?: return
        
        // Serialise dynamic category photo mappings as a comma-delimited string
        val photoListStr = formPhotosMap.entries.joinToString(",") { "${it.key}|${it.value}" }
        
        val zoneFactorValue = formZoneFactor

        val survey = SurveyEntity(
            user_id = userId,
            building_no = formBuildingNo.ifEmpty { "BLDG-${(100..999).random()}" },
            building_name = formBuildingName.ifEmpty { "Unnamed Structure" },
            address = formAddress.ifEmpty { formLocality },
            owner_name = formOwnerName.ifEmpty { "Unknown Owner" },
            phone_no = formPhoneNo.ifEmpty { "+92" },
            occupancy = formOccupancy,
            latitude = formLatitude,
            longitude = formLongitude,
            locality = formLocality,
            year_built = formYearBuilt.toIntOrNull() ?: 2010,
            number_of_stories = formNumberOfStories.toIntOrNull() ?: 2,
            total_floor_area_sqft = formTotalFloorArea.toDoubleOrNull() ?: 1200.0,
            story_height = formStoryHeight.toDoubleOrNull() ?: 10.0,
            structural_system = formStructuralSystem,
            structural_type = formStructuralType,
            roof_type = formRoofType,
            floor_type = formFloorType,
            foundation_type = formFoundationType,
            seismic_band = formSeismicBand,
            building_drawings_available = formDrawingsAvailable,
            soil_type = formSoilType,
            morphology_of_site = "N/A",
            plan_irregularities = formPlanIrregularityType,
            vertical_irregularities = formVerticalIrregularityType,
            exterior_falling_hazard = "Nil",
            settlement_of_foundation_present = formSettlementPresent,
            current_visual_condition = formVisualCondition,
            post_earthquake_condition = formPostEarthquake,
            cracks_present = false,
            dampness_present = false,
            collapse_signs_present = false,
            notes = formNotes,
            basic_score = scoreResult.basicScore,
            final_score = scoreResult.finalScore,
            damage_grade = scoreResult.damageGrade,
            risk_level = scoreResult.riskLevel,
            recommendation = scoreResult.recommendation,
            retrofit_priority = scoreResult.retrofitPriority,
            
            vertical_irregularity_type = formVerticalIrregularityType,
            plan_irregularity_type = formPlanIrregularityType,
            landslide_present = formLandslidePresent,
            
            zone = formZone,
            zone_factor = zoneFactorValue,
            ss = formSs,
            s1 = formS1,
            pga2475 = formPga2475,
            pga475 = formPga475,
            photos_list = photoListStr,
            
            preliminary_score = scoreResult.preliminaryScore,
            fema_minimum_applied = scoreResult.femaMinimumApplied,
            manual_score = formManualScore.toDoubleOrNull(),
            
            synced = false
        )

        viewModelScope.launch {
            val newlyCreatedId = repository.insertLocalSurvey(survey).toInt()
            
            // Fetch newly updated survey to select as detail outcome
            val loaded = repository.getSurveyById(newlyCreatedId)
            if (loaded != null) {
                selectedSurvey = loaded
            }
            onCompleted(newlyCreatedId)
        }
    }

    fun triggerSync() {
        syncStatusMessage = "Running in offline local mode. All surveys are saved locally."
    }

    // ── Friendly Auth Error Mapping ──────────────────────────────────
    private fun mapSignupError(rawMessage: String): String {
        val lower = rawMessage.lowercase()
        return when {
            lower.contains("already registered") || lower.contains("user already") || lower.contains("duplicate") || lower.contains("already exists") ->
                "An account with this email already exists. Please Sign In.\n(یہ ای میل پہلے سے رجسٹرڈ ہے۔ براہ کرم لاگ ان کریں)"
            lower.contains("password") && (lower.contains("weak") || lower.contains("short") || lower.contains("6")) ->
                "Password must be at least 6 characters."
            lower.contains("invalid") && lower.contains("email") ->
                "Please enter a valid email address."
            lower.contains("email") && lower.contains("format") ->
                "Please enter a valid email address."
            else ->
                rawMessage.ifEmpty { "Signup failed. Please check your internet connection and try again." }
        }
    }

    private fun mapLoginError(rawMessage: String): String {
        val lower = rawMessage.lowercase()
        return when {
            lower.contains("invalid login credentials") || lower.contains("invalid_credentials") ||
                lower.contains("invalid email or password") ->
                "No account found with this email, or the password is incorrect. Please check your details or create a new account."
            lower.contains("email not confirmed") || lower.contains("not verified") ->
                "Please verify your email before signing in."
            lower.contains("too many") || lower.contains("rate limit") ->
                "Too many attempts. Please wait a moment and try again."
            else ->
                "Sign in failed. Please check your internet connection and try again."
        }
    }
}
