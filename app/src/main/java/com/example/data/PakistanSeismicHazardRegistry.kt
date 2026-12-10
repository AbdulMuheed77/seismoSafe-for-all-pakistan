package com.example.data

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * PAKISTAN SEISMIC HAZARD REGISTRY (BCP-2021)
 *
 * Source of Truth: Approved 55 High-Seismic Districts from BCP-2021 Reference Dataset.
 * All low-seismic districts deliberately removed from this list must NOT be treated
 * as approved districts.
 */
object PakistanSeismicHazardRegistry {

    data class SeismicHazardLocation(
        val sequenceNo: Int,
        val region: String,             // Province / Territory
        val district: String,           // District name
        val centroidLat: Double,        // Representative latitude from XLSX
        val centroidLon: Double,        // Representative longitude from XLSX
        val ss: Double,                 // Ss (g) 2475 Years RP (2% PE in 50 Yrs)
        val s1: Double,                 // S1 (g) 2475 Years RP (2% PE in 50 Yrs)
        val pga475: Double,             // PGA (g) 475 Years RP (10% PE in 50 Yrs)
        val pga2475: Double,            // PGA (g) 2475 Years RP
        val localityAliases: List<String> = emptyList()
    ) {
        val zone: String
            get() = when {
                pga475 > 0.32 -> "Zone 4"
                pga475 > 0.24 -> "Zone 3"
                pga475 > 0.16 -> "Zone 2B"
                pga475 > 0.08 -> "Zone 2A"
                else -> "Zone 1"
            }

        val zoneFactor: Double
            get() = when (zone) {
                "Zone 4" -> 0.40
                "Zone 3" -> 0.30
                "Zone 2B" -> 0.20
                "Zone 2A" -> 0.15
                else -> 0.075
            }
    }

    object DistrictMatchingConfig {
        /**
         * Documented, configurable distance threshold in km.
         * Locations further than this radius from an approved district centroid
         * are classified as unsupported.
         */
        const val DEFAULT_MAX_RADIUS_KM = 50.0

        /**
         * Explicit custom threshold for expansive districts.
         */
        val DISTRICT_CUSTOM_RADIUS_KM = mapOf(
            "Awaran" to 70.0,
            "Washuk" to 70.0,
            "Khuzdar" to 65.0,
            "Kharan" to 65.0,
            "Gwadar" to 60.0,
            "Chitral" to 65.0,
            "Upper Kohistan" to 55.0,
            "Neelum" to 60.0,
            "Dera Bugti" to 60.0,
            "Kalat" to 60.0
        )

        /**
         * Ambiguity threshold in km. If two approved districts are within matching radius
         * and the difference between their distances is less than this value, the match is
         * flagged as ambiguous.
         */
        const val AMBIGUITY_THRESHOLD_KM = 4.0

        fun getMatchingRadiusKm(districtName: String): Double {
            return DISTRICT_CUSTOM_RADIUS_KM[districtName] ?: DEFAULT_MAX_RADIUS_KM
        }
    }

    data class HazardLookupResult(
        val isSupported: Boolean,
        val location: SeismicHazardLocation?,
        val distanceKm: Double,
        val isAmbiguous: Boolean = false,
        val competingDistrict: SeismicHazardLocation? = null,
        val matchedSubLocality: String? = null,
        val statusMessage: String
    )

    /**
     * APPROVED HIGH-SEISMIC DISTRICTS ONLY
     * Source of Truth: BCP-2021 Reference XLSX (Sheet 1: All Provinces)
     * Exactly 55 approved districts.
     */
    val APPROVED_LOCATIONS: List<SeismicHazardLocation> = listOf(
        SeismicHazardLocation(
            sequenceNo = 1,
            region = "Khyber Pakhtunkhwa",
            district = "Abbottabad",
            centroidLat = 34.1500,
            centroidLon = 73.2100,
            ss = 1.5596,
            s1 = 0.4996,
            pga475 = 0.3319,
            pga2475 = 0.6907,
            localityAliases = listOf("Havelian", "Nathia Gali", "Ayubia", "Mandian")
        ),
        SeismicHazardLocation(
            sequenceNo = 3,
            region = "Khyber Pakhtunkhwa",
            district = "Lower Kohistan",
            centroidLat = 35.1100,
            centroidLon = 73.0000,
            ss = 0.9697,
            s1 = 0.3581,
            pga475 = 0.2645,
            pga2475 = 0.4521,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 4,
            region = "Khyber Pakhtunkhwa",
            district = "Battagram",
            centroidLat = 34.6800,
            centroidLon = 73.0200,
            ss = 1.0356,
            s1 = 0.3506,
            pga475 = 0.2802,
            pga2475 = 0.4803,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 7,
            region = "Khyber Pakhtunkhwa",
            district = "Chitral",
            centroidLat = 35.8500,
            centroidLon = 71.7900,
            ss = 0.9540,
            s1 = 0.4098,
            pga475 = 0.2684,
            pga2475 = 0.4475,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 10,
            region = "Khyber Pakhtunkhwa",
            district = "Haripur",
            centroidLat = 33.9900,
            centroidLon = 72.9300,
            ss = 1.2187,
            s1 = 0.3650,
            pga475 = 0.3026,
            pga2475 = 0.5500,
            localityAliases = listOf("Haripur City", "Khanpur", "Hattar")
        ),
        SeismicHazardLocation(
            sequenceNo = 12,
            region = "Khyber Pakhtunkhwa",
            district = "Kohat",
            centroidLat = 33.5900,
            centroidLon = 71.4400,
            ss = 1.2051,
            s1 = 0.3410,
            pga475 = 0.2843,
            pga2475 = 0.5433,
            localityAliases = listOf("Kohat Cantt", "Lachi")
        ),
        SeismicHazardLocation(
            sequenceNo = 13,
            region = "Khyber Pakhtunkhwa",
            district = "Upper Kohistan",
            centroidLat = 35.3000,
            centroidLon = 73.2000,
            ss = 1.0507,
            s1 = 0.3818,
            pga475 = 0.2757,
            pga2475 = 0.4845,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 15,
            region = "Khyber Pakhtunkhwa",
            district = "Dir (Lower)",
            centroidLat = 34.7300,
            centroidLon = 71.8800,
            ss = 0.9953,
            s1 = 0.3659,
            pga475 = 0.2701,
            pga2475 = 0.4619,
            localityAliases = listOf("Timergara", "Chakdara", "Munda", "Samarbagh", "Lal Qila", "Khall")
        ),
        SeismicHazardLocation(
            sequenceNo = 16,
            region = "Khyber Pakhtunkhwa",
            district = "Malakand Protected Area",
            centroidLat = 34.5700,
            centroidLon = 71.9300,
            ss = 0.9356,
            s1 = 0.3417,
            pga475 = 0.2524,
            pga2475 = 0.4406,
            localityAliases = listOf("Batkhela", "Dargai", "Thana")
        ),
        SeismicHazardLocation(
            sequenceNo = 18,
            region = "Khyber Pakhtunkhwa",
            district = "Mansehra",
            centroidLat = 34.3300,
            centroidLon = 73.2000,
            ss = 1.1709,
            s1 = 0.3599,
            pga475 = 0.3159,
            pga2475 = 0.5564,
            localityAliases = listOf("Balakot", "Oghi", "Baffa", "Shinkiari")
        ),
        SeismicHazardLocation(
            sequenceNo = 20,
            region = "Khyber Pakhtunkhwa",
            district = "Nowshera",
            centroidLat = 34.0100,
            centroidLon = 71.9700,
            ss = 1.2259,
            s1 = 0.3688,
            pga475 = 0.3012,
            pga2475 = 0.5592,
            localityAliases = listOf("Nowshera Cantt", "Risalpur", "Pabbi", "Akora Khattak")
        ),
        SeismicHazardLocation(
            sequenceNo = 21,
            region = "Khyber Pakhtunkhwa",
            district = "Shangla",
            centroidLat = 34.7800,
            centroidLon = 72.6900,
            ss = 0.9725,
            s1 = 0.3518,
            pga475 = 0.2636,
            pga2475 = 0.4546,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 22,
            region = "Khyber Pakhtunkhwa",
            district = "Swabi",
            centroidLat = 34.1200,
            centroidLon = 72.4700,
            ss = 0.9554,
            s1 = 0.3390,
            pga475 = 0.2486,
            pga2475 = 0.4877,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 23,
            region = "Khyber Pakhtunkhwa",
            district = "Swat",
            centroidLat = 34.7700,
            centroidLon = 72.3600,
            ss = 1.0577,
            s1 = 0.3957,
            pga475 = 0.2670,
            pga2475 = 0.4789,
            localityAliases = listOf("Mingora", "Saidu Sharif", "Madyan", "Bahrain", "Kalam", "Matta")
        ),
        SeismicHazardLocation(
            sequenceNo = 25,
            region = "Khyber Pakhtunkhwa",
            district = "Tor Ghar",
            centroidLat = 34.6100,
            centroidLon = 72.7900,
            ss = 0.8085,
            s1 = 0.3312,
            pga475 = 0.2100,
            pga2475 = 0.3750,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 26,
            region = "Khyber Pakhtunkhwa",
            district = "Dir (Upper)",
            centroidLat = 35.2000,
            centroidLon = 72.0200,
            ss = 1.1123,
            s1 = 0.4104,
            pga475 = 0.2748,
            pga2475 = 0.5045,
            localityAliases = listOf("Dir City", "Dir", "Wari", "Sheringal", "Kumrat", "Kalkot", "Barawal")
        ),
        SeismicHazardLocation(
            sequenceNo = 27,
            region = "Punjab",
            district = "Attock",
            centroidLat = 33.7700,
            centroidLon = 72.3600,
            ss = 1.3080,
            s1 = 0.3756,
            pga475 = 0.3133,
            pga2475 = 0.5820,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 36,
            region = "Punjab",
            district = "Gujrat",
            centroidLat = 32.5700,
            centroidLon = 74.0800,
            ss = 1.9035,
            s1 = 0.6144,
            pga475 = 0.3195,
            pga2475 = 0.8333,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 50,
            region = "Punjab",
            district = "Narowal",
            centroidLat = 32.1000,
            centroidLon = 74.8700,
            ss = 1.9635,
            s1 = 0.6397,
            pga475 = 0.2817,
            pga2475 = 0.8579,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 56,
            region = "Punjab",
            district = "Rawalpindi",
            centroidLat = 33.6000,
            centroidLon = 73.0600,
            ss = 1.2295,
            s1 = 0.3708,
            pga475 = 0.3158,
            pga2475 = 0.5556,
            localityAliases = listOf("Rawalpindi Cantt", "Gujar Khan", "Murree", "Taxila", "Kahuta")
        ),
        SeismicHazardLocation(
            sequenceNo = 60,
            region = "Punjab",
            district = "Sialkot",
            centroidLat = 32.4900,
            centroidLon = 74.5400,
            ss = 1.9258,
            s1 = 0.6242,
            pga475 = 0.2729,
            pga2475 = 0.8393,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 67,
            region = "Sindh",
            district = "Jacobabad",
            centroidLat = 28.2800,
            centroidLon = 68.4400,
            ss = 0.8936,
            s1 = 0.3305,
            pga475 = 0.1840,
            pga2475 = 0.4131,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 96,
            region = "Balochistan",
            district = "Awaran",
            centroidLat = 26.3100,
            centroidLon = 65.1900,
            ss = 1.4646,
            s1 = 0.3344,
            pga475 = 0.2750,
            pga2475 = 0.5791,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 97,
            region = "Balochistan",
            district = "Barkhan",
            centroidLat = 29.9000,
            centroidLon = 69.5200,
            ss = 1.4974,
            s1 = 0.4312,
            pga475 = 0.3100,
            pga2475 = 0.6200,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 99,
            region = "Balochistan",
            district = "Dera Bugti",
            centroidLat = 29.0400,
            centroidLon = 69.1700,
            ss = 1.6967,
            s1 = 0.5107,
            pga475 = 0.4069,
            pga2475 = 0.7424,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 100,
            region = "Balochistan",
            district = "Gwadar",
            centroidLat = 25.1300,
            centroidLon = 62.3200,
            ss = 1.6839,
            s1 = 0.3637,
            pga475 = 0.2997,
            pga2475 = 0.6663,
            localityAliases = listOf("Gwadar Port", "Pasni", "Ormara", "Jiwani")
        ),
        SeismicHazardLocation(
            sequenceNo = 102,
            region = "Balochistan",
            district = "Sohbatpur",
            centroidLat = 28.5200,
            centroidLon = 68.5400,
            ss = 1.2243,
            s1 = 0.4160,
            pga475 = 0.2700,
            pga2475 = 0.5100,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 104,
            region = "Balochistan",
            district = "Jaffarabad",
            centroidLat = 29.0000,
            centroidLon = 68.4900,
            ss = 1.2547,
            s1 = 0.4186,
            pga475 = 0.2674,
            pga2475 = 0.5157,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 106,
            region = "Balochistan",
            district = "Kachhi",
            centroidLat = 29.4800,
            centroidLon = 67.6500,
            ss = 1.6837,
            s1 = 0.4845,
            pga475 = 0.3900,
            pga2475 = 0.7200,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 107,
            region = "Balochistan",
            district = "Kalat",
            centroidLat = 29.0200,
            centroidLon = 66.5900,
            ss = 1.1800,
            s1 = 0.3336,
            pga475 = 0.2933,
            pga2475 = 0.5320,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 109,
            region = "Balochistan",
            district = "Kharan",
            centroidLat = 28.5800,
            centroidLon = 65.4100,
            ss = 1.1285,
            s1 = 0.3193,
            pga475 = 0.2600,
            pga2475 = 0.5200,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 110,
            region = "Balochistan",
            district = "Khuzdar",
            centroidLat = 27.8100,
            centroidLon = 66.6200,
            ss = 1.1960,
            s1 = 0.3346,
            pga475 = 0.2889,
            pga2475 = 0.5374,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 111,
            region = "Balochistan",
            district = "Killa Abdullah",
            centroidLat = 30.6800,
            centroidLon = 66.6300,
            ss = 1.0917,
            s1 = 0.3661,
            pga475 = 0.2854,
            pga2475 = 0.4792,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 114,
            region = "Balochistan",
            district = "Lasbela",
            centroidLat = 26.2100,
            centroidLon = 66.2000,
            ss = 1.2076,
            s1 = 0.3363,
            pga475 = 0.2907,
            pga2475 = 0.5356,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 115,
            region = "Balochistan",
            district = "Loralai",
            centroidLat = 30.3700,
            centroidLon = 68.6000,
            ss = 1.2696,
            s1 = 0.3739,
            pga475 = 0.3040,
            pga2475 = 0.5723,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 119,
            region = "Balochistan",
            district = "Nushki",
            centroidLat = 29.5500,
            centroidLon = 66.0200,
            ss = 1.1374,
            s1 = 0.3594,
            pga475 = 0.2959,
            pga2475 = 0.5541,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 125,
            region = "Balochistan",
            district = "Washuk",
            centroidLat = 27.6300,
            centroidLon = 65.4400,
            ss = 1.3362,
            s1 = 0.3117,
            pga475 = 0.2850,
            pga2475 = 0.5800,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 128,
            region = "Azad Jammu & Kashmir",
            district = "Bagh",
            centroidLat = 33.9800,
            centroidLon = 73.7800,
            ss = 1.3842,
            s1 = 0.4026,
            pga475 = 0.3447,
            pga2475 = 0.6289,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 129,
            region = "Azad Jammu & Kashmir",
            district = "Bhimber",
            centroidLat = 32.9700,
            centroidLon = 74.0700,
            ss = 1.3199,
            s1 = 0.4070,
            pga475 = 0.3251,
            pga2475 = 0.6432,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 130,
            region = "Azad Jammu & Kashmir",
            district = "Hattian Bala",
            centroidLat = 34.3300,
            centroidLon = 73.8200,
            ss = 1.1983,
            s1 = 0.3384,
            pga475 = 0.2900,
            pga2475 = 0.5500,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 131,
            region = "Azad Jammu & Kashmir",
            district = "Haveli",
            centroidLat = 33.6800,
            centroidLon = 73.9800,
            ss = 1.2390,
            s1 = 0.3330,
            pga475 = 0.2980,
            pga2475 = 0.5600,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 132,
            region = "Azad Jammu & Kashmir",
            district = "Kotli",
            centroidLat = 33.5200,
            centroidLon = 73.9000,
            ss = 1.5720,
            s1 = 0.4582,
            pga475 = 0.3625,
            pga2475 = 0.7018,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 133,
            region = "Azad Jammu & Kashmir",
            district = "Mirpur",
            centroidLat = 33.1500,
            centroidLon = 73.7500,
            ss = 1.1884,
            s1 = 0.3904,
            pga475 = 0.3117,
            pga2475 = 0.5898,
            localityAliases = listOf("Mirpur City", "Dadyal", "Chaksawari")
        ),
        SeismicHazardLocation(
            sequenceNo = 134,
            region = "Azad Jammu & Kashmir",
            district = "Muzaffarabad",
            centroidLat = 34.3700,
            centroidLon = 73.4700,
            ss = 1.2528,
            s1 = 0.3785,
            pga475 = 0.3314,
            pga2475 = 0.6008,
            localityAliases = listOf("Muzaffarabad City", "Garhi Dupatta", "Patehika")
        ),
        SeismicHazardLocation(
            sequenceNo = 135,
            region = "Azad Jammu & Kashmir",
            district = "Neelum",
            centroidLat = 34.7200,
            centroidLon = 73.8800,
            ss = 1.0133,
            s1 = 0.3408,
            pga475 = 0.2490,
            pga2475 = 0.4639,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 136,
            region = "Azad Jammu & Kashmir",
            district = "Poonch (Rawalakot)",
            centroidLat = 33.8600,
            centroidLon = 73.7600,
            ss = 1.4667,
            s1 = 0.4259,
            pga475 = 0.3534,
            pga2475 = 0.6824,
            localityAliases = listOf("Rawalakot", "Hajira", "Abbaspur")
        ),
        SeismicHazardLocation(
            sequenceNo = 137,
            region = "Azad Jammu & Kashmir",
            district = "Sudhnoti",
            centroidLat = 33.5800,
            centroidLon = 73.7100,
            ss = 1.6279,
            s1 = 0.4755,
            pga475 = 0.3663,
            pga2475 = 0.7234,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 138,
            region = "FATA (Merged Districts)",
            district = "Bajaur",
            centroidLat = 34.6900,
            centroidLon = 71.5100,
            ss = 0.9993,
            s1 = 0.3639,
            pga475 = 0.2697,
            pga2475 = 0.4629,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 142,
            region = "FATA (Merged Districts)",
            district = "FR Kohat",
            centroidLat = 33.6800,
            centroidLon = 71.5200,
            ss = 1.1435,
            s1 = 0.3367,
            pga475 = 0.2843,
            pga2475 = 0.5433,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 144,
            region = "FATA (Merged Districts)",
            district = "FR Peshawar",
            centroidLat = 33.8000,
            centroidLon = 71.5500,
            ss = 1.2211,
            s1 = 0.3600,
            pga475 = 0.2153,
            pga2475 = 0.3969,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 147,
            region = "FATA (Merged Districts)",
            district = "Mohmand",
            centroidLat = 34.4300,
            centroidLon = 71.2100,
            ss = 0.9738,
            s1 = 0.3421,
            pga475 = 0.2620,
            pga2475 = 0.4543,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 151,
            region = "Islamabad Capital Territory",
            district = "Islamabad",
            centroidLat = 33.6900,
            centroidLon = 73.0700,
            ss = 1.3020,
            s1 = 0.3810,
            pga475 = 0.3148,
            pga2475 = 0.5841,
            localityAliases = listOf("Zero Point", "F-6", "F-7", "G-9", "I-8", "Blue Area")
        ),
        SeismicHazardLocation(
            sequenceNo = 153,
            region = "Gilgit-Baltistan",
            district = "Diamer",
            centroidLat = 35.5900,
            centroidLon = 74.1400,
            ss = 1.0401,
            s1 = 0.3752,
            pga475 = 0.2800,
            pga2475 = 0.4800,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 155,
            region = "Gilgit-Baltistan",
            district = "Ghizer",
            centroidLat = 36.2700,
            centroidLon = 73.7800,
            ss = 1.0147,
            s1 = 0.4048,
            pga475 = 0.2732,
            pga2475 = 0.4696,
            localityAliases = listOf()
        ),
        SeismicHazardLocation(
            sequenceNo = 156,
            region = "Gilgit-Baltistan",
            district = "Gilgit",
            centroidLat = 35.9200,
            centroidLon = 74.3100,
            ss = 1.2006,
            s1 = 0.3968,
            pga475 = 0.2977,
            pga2475 = 0.5396,
            localityAliases = listOf()
        ),
    )

    // Alias for backwards compatibility with any existing reference
    val LOCATIONS: List<SeismicHazardLocation> get() = APPROVED_LOCATIONS

    /**
     * Strict GPS Coordinate Validation & Nearest Approved District Matching
     *
     * 1. Rejects (0.0, 0.0) coordinates.
     * 2. Calculates distance to all 55 approved high-seismic districts using Haversine formula.
     * 3. Validates against configured district matching radius.
     * 4. Flags ambiguous boundary overlaps if two districts are nearly equidistant.
     * 5. Returns isSupported = false with clear unsupported message if outside approved coverage.
     */
    fun findHazardByCoordinates(latitude: Double, longitude: Double): HazardLookupResult {
        if (latitude == 0.0 && longitude == 0.0) {
            return HazardLookupResult(
                isSupported = false,
                location = null,
                distanceKm = 0.0,
                statusMessage = "GPS coordinates not yet acquired. Tap 'Auto Capture GPS' or select an approved district."
            )
        }

        // Rank all approved districts by distance
        val ranked = APPROVED_LOCATIONS.map { loc ->
            val dist = haversineDistanceKm(latitude, longitude, loc.centroidLat, loc.centroidLon)
            Pair(loc, dist)
        }.sortedBy { it.second }

        if (ranked.isEmpty()) {
            return HazardLookupResult(
                isSupported = false,
                location = null,
                distanceKm = 0.0,
                statusMessage = "This location is not within the application's supported high-seismic districts of Pakistan. Seismic hazard data is unavailable for this location."
            )
        }

        val (closest, minDistance) = ranked[0]
        val maxRadius = DistrictMatchingConfig.getMatchingRadiusKm(closest.district)

        // Strict validation: Must be within configured district radius
        if (minDistance > maxRadius) {
            return HazardLookupResult(
                isSupported = false,
                location = null,
                distanceKm = Math.round(minDistance * 10.0) / 10.0,
                statusMessage = "This location is not within the application's supported high-seismic districts of Pakistan. Seismic hazard data is unavailable for this location."
            )
        }

        // Boundary & Distance Safety: Check for overlapping/ambiguous matches
        var isAmbiguous = false
        var competing: SeismicHazardLocation? = null
        if (ranked.size > 1) {
            val (secondClosest, secondDist) = ranked[1]
            val secondMaxRadius = DistrictMatchingConfig.getMatchingRadiusKm(secondClosest.district)
            if (secondDist <= secondMaxRadius && (secondDist - minDistance) <= DistrictMatchingConfig.AMBIGUITY_THRESHOLD_KM) {
                isAmbiguous = true
                competing = secondClosest
            }
        }

        // Check sublocality aliases
        var matchedSubLocality: String? = null
        if (minDistance <= 25.0 && closest.localityAliases.isNotEmpty()) {
            matchedSubLocality = closest.localityAliases.firstOrNull()
        }

        val roundedDistance = Math.round(minDistance * 10.0) / 10.0

        return HazardLookupResult(
            isSupported = true,
            location = closest,
            distanceKm = roundedDistance,
            isAmbiguous = isAmbiguous,
            competingDistrict = competing,
            matchedSubLocality = matchedSubLocality,
            statusMessage = if (isAmbiguous) {
                "Location is near the boundary between ${closest.district} and ${competing?.district}. Assigned: ${closest.district}."
            } else {
                "Matched approved district: ${closest.district} ($roundedDistance km)"
            }
        )
    }

    /**
     * Search by name query strictly within the approved district list.
     * Never returns removed districts.
     */
    fun findHazardByName(query: String): SeismicHazardLocation? {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return null

        // 1. Direct match on approved district name
        val directMatch = APPROVED_LOCATIONS.firstOrNull { it.district.lowercase() == q }
        if (directMatch != null) return directMatch

        // 2. Direct match with normalized whitespace/parentheses
        val normQ = q.replace(" ", "").replace("(", "").replace(")", "")
        val normMatch = APPROVED_LOCATIONS.firstOrNull {
            it.district.lowercase().replace(" ", "").replace("(", "").replace(")", "") == normQ
        }
        if (normMatch != null) return normMatch

        // 3. Match on approved locality aliases
        val aliasMatch = APPROVED_LOCATIONS.firstOrNull { loc ->
            loc.localityAliases.any { it.lowercase() == q || it.lowercase().contains(q) || q.contains(it.lowercase()) }
        }
        if (aliasMatch != null) return aliasMatch

        // 4. Substring match on approved district name
        return APPROVED_LOCATIONS.firstOrNull {
            it.district.lowercase().contains(q) || q.contains(it.district.lowercase())
        }
    }

    /**
     * Validates if a district name is in the approved high-seismic list.
     */
    fun isApprovedDistrict(districtName: String): Boolean {
        return findHazardByName(districtName) != null
    }

    /**
     * Calculates the great-circle distance between two points in kilometers.
     */
    fun haversineDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
