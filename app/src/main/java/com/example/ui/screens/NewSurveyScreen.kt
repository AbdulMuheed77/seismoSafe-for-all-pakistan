package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NavigateBefore
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RvsScoringConfig
import com.example.ui.SeismoViewModel
import com.example.ui.components.StepProgressHeader
import androidx.compose.material3.MaterialTheme
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.PrimaryBlue

@Composable
fun NewSurveyScreen(
    viewModel: SeismoViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToResult: () -> Unit
) {
    val context = LocalContext.current
    var showHelpDialog by remember { mutableStateOf(false) }
    var helpTitle by remember { mutableStateOf("") }
    var helpText by remember { mutableStateOf("") }
    var helpUrduText by remember { mutableStateOf("") }
    
    var showSummaryReviewDialog by remember { mutableStateOf(false) }
    
    // Camera trigger state
    var showCameraSelectionDialog by remember { mutableStateOf(false) }
    var selectedCategoryForPhoto by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<android.net.Uri?>(null) }

    fun createTempFileUri(ctx: android.content.Context): android.net.Uri {
        val tempFile = java.io.File.createTempFile("camera_capture_", ".jpg", ctx.cacheDir).apply {
            createNewFile()
            deleteOnExit()
        }
        return androidx.core.content.FileProvider.getUriForFile(
            ctx,
            "${ctx.packageName}.fileprovider",
            tempFile
        )
    }

    val cameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            val uri = photoUri
            if (uri != null) {
                viewModel.uploadAndRegisterPhoto(context, selectedCategoryForPhoto, uri) { msg, isSuccess ->
                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val galleryLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            viewModel.uploadAndRegisterPhoto(context, selectedCategoryForPhoto, uri) { msg, isSuccess ->
                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    val cameraPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                val uri = createTempFileUri(context)
                photoUri = uri
                cameraLauncher.launch(uri)
            } catch (e: Exception) {
                android.widget.Toast.makeText(context, "Error starting camera: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
            }
        } else {
            android.widget.Toast.makeText(context, "Camera permission is required.", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    val triggerHelp: (String, String, String) -> Unit = { title, en, ur ->
        helpTitle = title
        helpText = en
        helpUrduText = ur
        showHelpDialog = true
    }

    val stepTitle = when (viewModel.currentStep) {
        1 -> "Building Information"
        2 -> "Location & Hazard"
        3 -> "Building Dimensions"
        4 -> "Structural System"
        5 -> "Soil & Irregularities"
        else -> "Photos & Field Notes"
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Box(modifier = Modifier.statusBarsPadding()) {
                StepProgressHeader(
                    currentStep = viewModel.currentStep,
                    totalSteps = 6,
                    stepTitle = stepTitle,
                    onBack = onNavigateBack,
                    onHelp = {
                        triggerHelp(
                            stepTitle,
                            "Complete all required fields for Step ${viewModel.currentStep} of 6.",
                            "مرحلہ ${viewModel.currentStep} کی تمام معلومات مکمل کریں۔"
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // Step Progress Indicator Block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {

                // Inline Dot Stepper Indicator
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (i in 1..6) {
                        val active = i == viewModel.currentStep
                        val completed = i < viewModel.currentStep
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (active) PrimaryBlue 
                                    else if (completed) PrimaryBlue.copy(alpha = 0.5f) 
                                    else Color(0xFFE2E8F0)
                                )
                        )
                    }
                }
            }

            // Scrollable Forms Container
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (viewModel.currentStep) {
                    1 -> Step1BuildingInfo(viewModel, triggerHelp)
                    2 -> Step2GpsLocation(viewModel, triggerHelp)
                    3 -> Step3BuildingDetails(viewModel, triggerHelp)
                    4 -> Step4StructuralInfo(viewModel, triggerHelp)
                    5 -> Step5SiteAndIrregularities(viewModel, triggerHelp)
                    6 -> Step6DamageObservationAndPhotos(
                        viewModel = viewModel,
                        triggerHelp = triggerHelp,
                        onTriggerCamera = { category ->
                            selectedCategoryForPhoto = category
                            showCameraSelectionDialog = true
                        }
                    )
                }
            }

            // Stepper Navigation Buttons Bottom Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .background(Color.White)
                    .border(BorderStroke(1.dp, Color(0xFFE2E8F0)))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (viewModel.currentStep > 1) {
                    Button(
                        onClick = { viewModel.currentStep-- },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF1F5F9), 
                            contentColor = Color(0xFF334155)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Default.NavigateBefore, "Prev Icon")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Back / پیچھے", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }

                Button(
                    onClick = {
                        if (viewModel.currentStep < 6) {
                            if (validateStep(viewModel, viewModel.currentStep, context)) {
                                viewModel.currentStep++
                            }
                        } else {
                            // Show the final summary review dialog before calculating RVS score
                            if (validateStep(viewModel, 6, context)) {
                                showSummaryReviewDialog = true
                            }
                        }
                    },
                    enabled = if (viewModel.currentStep == 2) viewModel.isLocationSupported else true,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFCBD5E1),
                        disabledContentColor = Color(0xFF94A3B8)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .weight(1.2f)
                        .testTag("step_action_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        if (viewModel.currentStep < 6) {
                            Text("Next Step / آگے بڑھیں", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (viewModel.currentStep == 2 && !viewModel.isLocationSupported) Color(0xFF94A3B8) else Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Default.NavigateNext, "Next Icon", tint = if (viewModel.currentStep == 2 && !viewModel.isLocationSupported) Color(0xFF94A3B8) else Color.White)
                        } else {
                            Icon(Icons.Default.Check, "Score Icon", tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Review & Save / جائزہ لیں", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Help Dialog Tooltip Representation
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = {
                Text(
                    text = helpTitle,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = helpText,
                        fontSize = 14.sp,
                        color = Color(0xFF334155),
                        lineHeight = 20.sp
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC), shape = RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFCBD5E1), shape = RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = helpUrduText,
                            fontSize = 13.sp,
                            color = Color(0xFF0F172A),
                            lineHeight = 22.sp,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("OK / ٹھیک ہے", fontWeight = FontWeight.Bold, color = PrimaryBlue)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }

    // Bottom-sheet-styled Photography Dialog
    if (showCameraSelectionDialog) {
        AlertDialog(
            onDismissRequest = { showCameraSelectionDialog = false },
            title = {
                Column {
                    Text("Select Attachment Method", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryBlue)
                    Text("بلڈنگ کی تصویر محفوظ کریں ($selectedCategoryForPhoto)", fontSize = 12.sp, color = Color.Gray)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        "Please capture a photo using the device camera or select a digital file directly from your gallery:",
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                    
                    if (viewModel.isUploadingPhoto) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = PrimaryBlue
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Uploading file, please wait...", fontSize = 12.sp, color = Color.Gray)
                        }
                    }

                    // Button 1: Take Photo / کیمرہ
                    Button(
                        onClick = {
                            val checkPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                                context,
                                android.Manifest.permission.CAMERA
                            )
                            if (checkPermission == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                try {
                                    val uri = createTempFileUri(context)
                                    photoUri = uri
                                    cameraLauncher.launch(uri)
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(context, "Error starting camera: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                            }
                            showCameraSelectionDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CameraAlt, "Take Photo")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Take Photo / کیمرہ استعمال کریں", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Button 2: Choose from Gallery / گیلری
                    Button(
                        onClick = {
                            galleryLauncher.launch("image/*")
                            showCameraSelectionDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PhotoLibrary, "Choose from Gallery")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Choose from Gallery / گیلری سے منتخب کریں", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showCameraSelectionDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }

    // PRE-Submission Interactive Summary Review Dialog
    if (showSummaryReviewDialog) {
        AlertDialog(
            onDismissRequest = { showSummaryReviewDialog = false },
            title = {
                Column {
                    Text("Review Assessment Summary", fontWeight = FontWeight.Bold, color = PrimaryBlue, fontSize = 18.sp)
                    Text("سروے اور معلومات کا آخری جائزہ", fontSize = 12.sp, color = Color.Gray)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(maxHeight = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Please verify all building parameters are correctly entered before computing the final hazard risk quotient index:", fontSize = 12.sp)

                    SummaryRow("Location (BCP-2021)", "${viewModel.detectedDistrict}, ${viewModel.detectedProvince}", false)
                    SummaryRow("Spectral Ss / S1", "Ss: ${String.format(java.util.Locale.US, "%.4f", viewModel.formSs)}g • S1: ${String.format(java.util.Locale.US, "%.4f", viewModel.formS1)}g", true)
                    SummaryRow("Building No / Name", "[${viewModel.formBuildingNo}] ${viewModel.formBuildingName}", false)
                    SummaryRow("Owner / Phone", "${viewModel.formOwnerName} (${viewModel.formPhoneNo})", false)
                    SummaryRow("Occupancy / Locality", "${viewModel.formOccupancy} • ${viewModel.formLocality}", false)
                    SummaryRow("Year Built", viewModel.formYearBuilt, false)
                    SummaryRow("Structural Framing", if (viewModel.formStructuralSystem == "C3") "Concrete Frame with Masonry Infill" else viewModel.formStructuralSystem, true)
                    SummaryRow("Vertical Irregularity", viewModel.formVerticalIrregularityType, viewModel.formVerticalIrregularityType != "Nil")
                    SummaryRow("Plan Irregularity", viewModel.formPlanIrregularityType, viewModel.formPlanIrregularityType != "Nil")
                    SummaryRow("Soil Type", viewModel.formSoilType, viewModel.formSoilType == "A" || viewModel.formSoilType == "B")
                    SummaryRow("Landslide Hazard", if (viewModel.formLandslidePresent) "YES" else "No", viewModel.formLandslidePresent)
                    
                    val pCount = viewModel.formPhotosMap.size
                    SummaryRow("Total Photo Assets", "$pCount of 5 uploaded", pCount > 0)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!viewModel.isLocationSupported || viewModel.formZone.isBlank() || viewModel.formSs <= 0.0) {
                            Toast.makeText(
                                context,
                                "This location is not within the application's supported high-seismic districts of Pakistan. Seismic hazard data is unavailable.",
                                Toast.LENGTH_LONG
                            ).show()
                            return@Button
                        }
                        showSummaryReviewDialog = false
                        viewModel.calculateRvsScore()
                        onNavigateToResult()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E))
                ) {
                    Text("Confirm & Calculate / آگے بڑھیں", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSummaryReviewDialog = false }) {
                    Text("Edit / ترمیم", color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }
}

@Composable
fun SummaryRow(label: String, value: String, isHighlight: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isHighlight) Color(0xFFEFF6FF) else Color.Transparent, shape = RoundedCornerShape(6.dp))
            .padding(vertical = 4.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), modifier = Modifier.weight(1f))
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A), textAlign = TextAlign.Right, modifier = Modifier.weight(1.5f))
    }
}

private fun validateStep(viewModel: SeismoViewModel, step: Int, context: android.content.Context): Boolean {
    if (step == 1) {
        if (viewModel.formBuildingNo.isBlank()) {
            Toast.makeText(context, "Please enter a Building Number (عمارت کا نمبر درج کریں)", Toast.LENGTH_SHORT).show()
            return false
        }
        if (viewModel.formBuildingName.isBlank()) {
            Toast.makeText(context, "Please enter a Building Name (عمارت کا نام درج کریں)", Toast.LENGTH_SHORT).show()
            return false
        }
    } else if (step == 2) {
        if (!viewModel.isLocationSupported || viewModel.formZone.isBlank() || viewModel.formSs <= 0.0) {
            Toast.makeText(
                context,
                "This location is not within the application's supported high-seismic districts of Pakistan. Seismic hazard data is unavailable for this location.",
                Toast.LENGTH_LONG
            ).show()
            return false
        }
        if (viewModel.formLocality.isBlank()) {
            Toast.makeText(context, "Please enter an Area Locality name (علاقہ درج کریں)", Toast.LENGTH_SHORT).show()
            return false
        }
    } else if (step == 3) {
        if (viewModel.formYearBuilt.toIntOrNull() == null) {
            Toast.makeText(context, "Please enter a valid numeric Year Built (سالِ تعمیر درج کریں)", Toast.LENGTH_SHORT).show()
            return false
        }
        if (viewModel.formNumberOfStories.toIntOrNull() == null) {
            Toast.makeText(context, "Please enter number of stories (منزلوں کی تعداد درج کریں)", Toast.LENGTH_SHORT).show()
            return false
        }
    }
    return true
}

@Composable
fun surveyTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color(0xFF0F172A),
    unfocusedTextColor = Color(0xFF0F172A),
    disabledTextColor = Color(0xFF1E293B),
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    focusedPlaceholderColor = Color(0xFF64748B),
    unfocusedPlaceholderColor = Color(0xFF64748B),
    disabledPlaceholderColor = Color(0xFF94A3B8),
    focusedLabelColor = PrimaryBlue,
    unfocusedLabelColor = Color(0xFF334155),
    disabledLabelColor = Color(0xFF475569),
    focusedBorderColor = PrimaryBlue,
    unfocusedBorderColor = Color(0xFF94A3B8),
    disabledBorderColor = Color(0xFFCBD5E1),
    cursorColor = PrimaryBlue
)

// STEP 1 - Building Info
@Composable
fun Step1BuildingInfo(
    viewModel: SeismoViewModel,
    triggerHelp: (String, String, String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("1. Building Identity / عمارت کا تعارف", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                IconButton(onClick = {
                    triggerHelp(
                        "Building Details Help",
                        "Provide basic identity and owner credentials. Unique building number acts as the physical field identification key.",
                        "عمودی نوعیت اور مالکانہ حقوق کی شناخت کے لیئے عمارت کا تعارف اور مالک کا نام فراہم کریں۔ مستقل نمبر فیلڈ کی تصدیق کا عمل آسان بناتا ہے۔"
                    )
                }) {
                    Icon(Icons.Default.HelpOutline, "Help Info", tint = PrimaryBlue)
                }
            }

            // Building Identification Fields

            OutlinedTextField(
                value = viewModel.formBuildingNo,
                onValueChange = { viewModel.formBuildingNo = it },
                label = { Text("Building Number") },
                placeholder = { Text("عمارت کا نمبر (e.g., BLDG-101)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("bldg_no_input"),
                shape = RoundedCornerShape(10.dp),
                colors = surveyTextFieldColors()
            )

            OutlinedTextField(
                value = viewModel.formBuildingName,
                onValueChange = { viewModel.formBuildingName = it },
                label = { Text("Building Name") },
                placeholder = { Text("عمارت کا نام") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("bldg_name_input"),
                shape = RoundedCornerShape(10.dp),
                colors = surveyTextFieldColors()
            )

            OutlinedTextField(
                value = viewModel.formAddress,
                onValueChange = { viewModel.formAddress = it },
                label = { Text("Street Address") },
                placeholder = { Text("پتہ") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = surveyTextFieldColors()
            )

            OutlinedTextField(
                value = viewModel.formOwnerName,
                onValueChange = { viewModel.formOwnerName = it },
                label = { Text("Owner / Contact") },
                placeholder = { Text("مالک کا نام") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = surveyTextFieldColors()
            )

            OutlinedTextField(
                value = viewModel.formPhoneNo,
                onValueChange = { viewModel.formPhoneNo = it },
                label = { Text("Phone Number") },
                placeholder = { Text("فون نمبر") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = surveyTextFieldColors()
            )

            Column {
                Text(
                    "Occupancy Category / عمارت کے استعمال کی نوعیت", 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 13.sp,
                    color = Color(0xFF0F172A)
                )
                Spacer(modifier = Modifier.height(4.dp))
                RowSelector(
                    options = listOf("Residential", "Commercial", "Government", "Religious"),
                    selected = viewModel.formOccupancy,
                    onSelected = { viewModel.formOccupancy = it }
                )
            }
        }
    }
}

// STEP 2 - GPS
@Composable
fun Step2GpsLocation(
    viewModel: SeismoViewModel,
    triggerHelp: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.captureGps(context)
        } else {
            android.widget.Toast.makeText(context, "Precise location permission is required.", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("2. GPS Coordinates / جائے وقوع معلوم کریں", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                IconButton(onClick = {
                    triggerHelp(
                        "GPS Location Calibration",
                        "SeismoSafe utilizes GPS geo-coordinates to anchor building evaluations into localized KPK hazard quadrants.",
                        "زلزلے کے جائزے کو مقامی نقشے سے جوڑنے کے لیے موبائل کا جی پی ایس منتخب کریں۔ دیر اپر کے درست نقاط حاصل کرنے میں مدد ملے۔"
                    )
                }) {
                    Icon(Icons.Default.HelpOutline, null, tint = PrimaryBlue)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEFF6FF), shape = RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFFBFDBFE), shape = RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Icon(Icons.Default.Info, null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "GPS coordinates are used to identify the applicable district and automatically retrieve the official BCP-2021 seismic parameters Ss and S1.",
                    fontSize = 11.sp,
                    color = Color(0xFF1E3A8A)
                )
            }


            if (viewModel.isLocationSupported) {
                // AUTO-DETECTED BCP-2021 SEISMIC HAZARD CARD
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                    border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Check, null, tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Auto-Detected BCP-2021 Hazard Profile",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF166534)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "${viewModel.detectedDistrict}, ${viewModel.detectedProvince} (Offset: ${viewModel.detectedDistanceKm} km)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF15803D)
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Ss (0.2s)", fontSize = 10.sp, color = Color(0xFF475569), maxLines = 1, softWrap = false)
                                Text("${String.format(java.util.Locale.US, "%.4f", viewModel.formSs)}g", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("S1 (1.0s)", fontSize = 10.sp, color = Color(0xFF475569), maxLines = 1, softWrap = false)
                                Text("${String.format(java.util.Locale.US, "%.4f", viewModel.formS1)}g", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            }
                        }
                    }
                }

                if (viewModel.isLocationAmbiguous && viewModel.ambiguousDistrictNotice != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Info, null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                viewModel.ambiguousDistrictNotice ?: "",
                                fontSize = 11.sp,
                                color = Color(0xFF92400E),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            } else {
                // UNSUPPORTED LOCATION WARNING CARD
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    border = BorderStroke(1.5.dp, Color(0xFFF87171)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, null, tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Location Not Supported / مقام غیر منظور شدہ",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF991B1B)
                            )
                        }
                        Text(
                            "This location is not within the application's supported high-seismic districts of Pakistan. Seismic hazard data is unavailable for this location.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFB91C1C),
                            lineHeight = 17.sp
                        )
                        Text(
                            "یہ مقام پاکستان کے منظور شدہ زیادہ زلزلہ خیز اضلاع میں شامل نہیں ہے۔ اس مقام کے لیے زلزلہ کے خطرے کا ڈیٹا دستیاب نہیں ہے۔",
                            fontSize = 12.sp,
                            color = Color(0xFF7F1D1D),
                            lineHeight = 19.sp,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (viewModel.detectedDistanceKm > 0.0) {
                            Text(
                                "Distance to nearest approved district centroid: ${viewModel.detectedDistanceKm} km",
                                fontSize = 11.sp,
                                color = Color(0xFF7F1D1D)
                            )
                        }
                        Text(
                            "Assessment submission is disabled until an approved district is selected.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF991B1B)
                        )
                    }
                }
            }

            if (viewModel.isCapturingLocation) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = PrimaryBlue
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Acquiring GPS sensor coordinates...", fontSize = 12.sp, color = Color.Gray)
                }
            }

            if (viewModel.locationError != null && viewModel.isLocationSupported) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFEF2F2), shape = RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFFCA5A5), shape = RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, null, tint = Color.Red, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        viewModel.locationError ?: "Could not get location, please try again",
                        fontSize = 11.sp,
                        color = Color(0xFF991B1B)
                    )
                }
            }

            Button(
                onClick = {
                    val checkPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                        context,
                        android.Manifest.permission.ACCESS_FINE_LOCATION
                    )
                    if (checkPermission == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        viewModel.captureGps(context)
                    } else {
                        permissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("capture_gps_button"),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, "GPS Info", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Auto Capture GPS / خودکار لوکیشن تلاش کریں", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                }
            }

            // MANUAL DISTRICT SELECTION (Approved Districts Only)
            var showDistrictDialog by remember { mutableStateOf(false) }
            var districtSearchQuery by remember { mutableStateOf("") }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        districtSearchQuery = ""
                        showDistrictDialog = true
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Manual District Selection / منظور شدہ ضلع منتخب کریں",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF475569)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            if (viewModel.isLocationSupported) "${viewModel.detectedDistrict} (${viewModel.detectedProvince})" else "Tap to choose from 55 approved high-seismic districts",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (viewModel.isLocationSupported) PrimaryBlue else Color(0xFFDC2626)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(PrimaryBlue.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("55 Approved", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    }
                }
            }

            if (showDistrictDialog) {
                val filteredDistricts = remember(districtSearchQuery) {
                    if (districtSearchQuery.isBlank()) {
                        com.example.data.PakistanSeismicHazardRegistry.APPROVED_LOCATIONS
                    } else {
                        com.example.data.PakistanSeismicHazardRegistry.APPROVED_LOCATIONS.filter {
                            it.district.contains(districtSearchQuery, ignoreCase = true) ||
                            it.region.contains(districtSearchQuery, ignoreCase = true) ||
                            it.localityAliases.any { alias -> alias.contains(districtSearchQuery, ignoreCase = true) }
                        }
                    }
                }

                AlertDialog(
                    onDismissRequest = { showDistrictDialog = false },
                    title = {
                        Column {
                            Text("Approved High-Seismic Districts", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryBlue)
                            Text("منظور شدہ زیادہ زلزلہ خیز اضلاع (55 Districts)", fontSize = 12.sp, color = Color.Gray)
                        }
                    },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = districtSearchQuery,
                                onValueChange = { districtSearchQuery = it },
                                placeholder = { Text("Search district (e.g. Abbottabad, Swat, Awaran)...", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = surveyTextFieldColors()
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .sizeIn(maxHeight = 320.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (filteredDistricts.isEmpty()) {
                                    Text(
                                        "No matching approved district found.\nDistricts removed from BCP-2021 are not supported.",
                                        fontSize = 12.sp,
                                        color = Color.Red,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                } else {
                                    filteredDistricts.forEach { dist ->
                                        val isCurrent = viewModel.isLocationSupported && dist.district.equals(viewModel.detectedDistrict, ignoreCase = true)
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.selectApprovedDistrict(dist)
                                                    showDistrictDialog = false
                                                },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isCurrent) Color(0xFFEFF6FF) else Color(0xFFF8FAFC)
                                            ),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isCurrent) PrimaryBlue else Color(0xFFE2E8F0)
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        dist.district,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF0F172A)
                                                    )
                                                    Text(
                                                        "${dist.region} • Ss: ${dist.ss}g • S1: ${dist.s1}g",
                                                        fontSize = 11.sp,
                                                        color = Color(0xFF64748B)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showDistrictDialog = false }) {
                            Text("Close / بند کریں", fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = Color.White
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.Checkbox(
                    checked = viewModel.isManualLocationEntry,
                    onCheckedChange = { viewModel.isManualLocationEntry = it }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Enter coordinate values manually / دستی لوکیشن درج کریں", 
                    fontSize = 12.sp, 
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF475569)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = if (viewModel.isManualLocationEntry) viewModel.formLatitudeText else (if (viewModel.formLatitude == 0.0) "" else String.format(java.util.Locale.US, "%.2f", viewModel.formLatitude)),
                    onValueChange = { newValue ->
                        if (viewModel.isManualLocationEntry) {
                            viewModel.formLatitudeText = newValue
                            val parsed = newValue.toDoubleOrNull()
                            if (parsed != null) {
                                viewModel.formLatitude = parsed
                                viewModel.updateHazardFromCoordinates(parsed, viewModel.formLongitude)
                            }
                        }
                    },
                    label = { Text("Latitude") },
                    placeholder = { Text("عرض بلد (e.g. 34.02)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    readOnly = !viewModel.isManualLocationEntry,
                    colors = surveyTextFieldColors()
                )

                OutlinedTextField(
                    value = if (viewModel.isManualLocationEntry) viewModel.formLongitudeText else (if (viewModel.formLongitude == 0.0) "" else String.format(java.util.Locale.US, "%.2f", viewModel.formLongitude)),
                    onValueChange = { newValue ->
                        if (viewModel.isManualLocationEntry) {
                            viewModel.formLongitudeText = newValue
                            val parsed = newValue.toDoubleOrNull()
                            if (parsed != null) {
                                viewModel.formLongitude = parsed
                                viewModel.updateHazardFromCoordinates(viewModel.formLatitude, parsed)
                            }
                        }
                    },
                    label = { Text("Longitude") },
                    placeholder = { Text("طول بلد (e.g. 71.52)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    readOnly = !viewModel.isManualLocationEntry,
                    colors = surveyTextFieldColors()
                )
            }

            OutlinedTextField(
                value = viewModel.formLocality,
                onValueChange = {
                    viewModel.formLocality = it
                    // Mark as user-typed so GPS auto-capture doesn't silently overwrite it.
                    // (The user can still press "Auto Capture GPS" to refresh — that resets the flag.)
                    viewModel.isLocalityAutoResolved = false
                },
                label = { Text("Locality") },
                placeholder = { Text("علاقہ (e.g., Dir City)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = surveyTextFieldColors()
            )
        }
    }
}

// STEP 3 - Building Details
@Composable
fun Step3BuildingDetails(
    viewModel: SeismoViewModel,
    triggerHelp: (String, String, String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "3. Sizing & Age / عمارت کی پیمائش اور عمر",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue,
                    modifier = Modifier.weight(1f),
                    softWrap = true
                )
                IconButton(onClick = {
                    triggerHelp(
                        "Building Dimensions Sizing",
                        "Year built dictates material fatigue; levels and story height directly amplify the cantilever moment during vibration.",
                        "تعمیر کا سال عمارت کے گرنے کے مادی تھکاوٹ کے خطرہ کا اندازہ لگاتا ہے۔ منزلوں کی تعداد وزنی دباؤ بڑھاتی ہے۔"
                    )
                }) {
                    Icon(Icons.Default.HelpOutline, null, tint = PrimaryBlue)
                }
            }

            OutlinedTextField(
                value = viewModel.formYearBuilt,
                onValueChange = { viewModel.formYearBuilt = it },
                label = { Text("Year Built") },
                placeholder = { Text("تعمیر کا سال (e.g. 2012)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().testTag("year_built_input"),
                shape = RoundedCornerShape(10.dp),
                colors = surveyTextFieldColors()
            )

            OutlinedTextField(
                value = viewModel.formNumberOfStories,
                onValueChange = { viewModel.formNumberOfStories = it },
                label = { Text("Number of Stories") },
                placeholder = { Text("منزلوں کی تعداد") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = surveyTextFieldColors()
            )

            OutlinedTextField(
                value = viewModel.formTotalFloorArea,
                onValueChange = { viewModel.formTotalFloorArea = it },
                label = { Text("Total Floor Area (sqft)") },
                placeholder = { Text("کل رقبہ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = surveyTextFieldColors()
            )

            OutlinedTextField(
                value = viewModel.formStoryHeight,
                onValueChange = { viewModel.formStoryHeight = it },
                label = { Text("Avg Story Height (ft)") },
                placeholder = { Text("اوسط فرشی اونچائی") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = surveyTextFieldColors()
            )
        }
    }
}

// STEP 4 - Structural Info
@Composable
fun Step4StructuralInfo(
    viewModel: SeismoViewModel,
    triggerHelp: (String, String, String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("4. Technical Composition / فنی تفصیلات", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                IconButton(onClick = {
                    triggerHelp(
                        "Structural Framework Help",
                        "CM: Confined masonry (Safe)\nURM: Unreinforced masonry (Highly vulnerable)\nRC Frame with Infill: Concrete frame with masonry infill\nStone Masonry: Highly vulnerable traditional dry walls",
                        "سی ایم (Confined Masonry) سب سے زیادہ محفوظ تعمیر ہے؛ یو آر ایم (Unreinforced Masonry) بغیر کنکریٹ بیم کے بنی اینٹیں ہیں جو شدید حادثے کا سبب بنتی ہیں۔"
                    )
                }) {
                    Icon(Icons.Default.HelpOutline, null, tint = PrimaryBlue)
                }
            }

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Structural System / عمارت کا ڈھانچہ", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.Default.Info, 
                        null, 
                        tint = PrimaryBlue, 
                        modifier = Modifier
                            .size(16.dp)
                            .clickable {
                                triggerHelp(
                                    "Structural Framework Categories",
                                    "URM = Brick walls without concrete bands or columns\nCM = Brick walls with concrete bands and columns at corners\nStone Masonry = Walls made of stones without cement or bands\nRC Frame with Infill = Concrete frame with brick walls inside",
                                    "سی ایم (CM) = کونوں پر کنکریٹ بیم اور کالمز والی اینٹوں کی دیواریں\nیو آر ایم (URM) = کنکریٹ بیم کے بغیر اینٹوں کی دیواریں\nپتھر کی چنائی (Stone Masonry) = سیمنٹ یا بیم کے بغیر پتھروں سے بنی دیواریں\nآر سی فریم (RC Frame with Infill) = اندر اینٹوں کی دیواروں والا کنکریٹ فریم"
                                )
                            }
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                RowSelector(
                    options = listOf("URM", "CM", "Stone Masonry", "C3"),
                    selected = viewModel.formStructuralSystem,
                    onSelected = { viewModel.formStructuralSystem = it },
                    displayLabels = mapOf("C3" to "RC Frame with Infill")
                )
            }

            Column {
                Text("Engineering Standard / انجینئرنگ کا معیار", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                RowSelector(
                    options = listOf("Non Engineered", "Semi Engineered", "Engineered"),
                    selected = viewModel.formStructuralType,
                    onSelected = { viewModel.formStructuralType = it }
                )
            }

            Column {
                Text("Roof Framing / چھت کی قسم", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                RowSelector(
                    options = listOf("Wooden Truss", "Steel Truss", "RCC", "Timber"),
                    selected = viewModel.formRoofType,
                    onSelected = { viewModel.formRoofType = it }
                )
            }

            Column {
                Text("Foundation Type / بنیادوں کی قسم", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                RowSelector(
                    options = listOf("Plain Concrete", "Reinforced Concrete", "Stone Masonry"),
                    selected = viewModel.formFoundationType,
                    onSelected = { viewModel.formFoundationType = it }
                )
            }

            Column {
                Text("Seismic Tie Bands / زلزلاتی بیمز", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                RowSelector(
                    options = listOf("None", "Roof", "Plinth", "Lintel", "Roof + Plinth", "Roof + Lintel"),
                    selected = viewModel.formSeismicBand,
                    onSelected = { viewModel.formSeismicBand = it }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Original Drawings Available? / نقشہ دستیاب ہے؟", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Access to engineered plans", fontSize = 11.sp, color = Color.Gray)
                }
                Switch(
                    checked = viewModel.formDrawingsAvailable,
                    onCheckedChange = { viewModel.formDrawingsAvailable = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryBlue)
                )
            }
        }
    }
}

// STEP 5 - Irregularities & Hazards (Thesis Table 3-7)
@Composable
fun Step5SiteAndIrregularities(
    viewModel: SeismoViewModel,
    triggerHelp: (String, String, String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("5. Irregularities & Hazards / بے قاعدگیاں", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                IconButton(onClick = {
                    triggerHelp(
                        "Scoring Factors (Table 3-7)",
                        "These fields directly affect the RVS score per Modified methodology.\n\nVertical Irregularity: Severe types (-0.7) include Sloping Site, Soft Story, Out of Plane Setback, Short Column. Moderate types (-0.4) include In-Plane Setback, Split Level.\n\nPlan Irregularity: -0.5 for RC Frame with Infill/CM, -0.4 for URM/Stone Masonry.\n\nSoil Type A or B: +0.3 bonus.\n\nLandslide: -0.8 penalty.",
                        "یہ فیلڈز براہ راست RVS اسکور پر اثر ڈالتے ہیں۔ عمودی بے قاعدگی، منصوبے کی بے قاعدگی، مٹی کی قسم اور لینڈ سلائیڈ کا خطرہ شامل ہے۔"
                    )
                }) {
                    Icon(Icons.Default.HelpOutline, null, tint = PrimaryBlue)
                }
            }

            // Scoring reference info banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEFF6FF), shape = RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFFBFDBFE), shape = RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Icon(Icons.Default.Info, null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    RvsScoringConfig.SOURCE_REFERENCE,
                    fontSize = 10.sp,
                    color = Color(0xFF1E3A8A)
                )
            }

            // Vertical Irregularity
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Vertical Irregularity / عمودی بے قاعدگی", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.Default.Info,
                        null,
                        tint = PrimaryBlue,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable {
                                triggerHelp(
                                    "Vertical Irregularity Types",
                                    "SEVERE (-0.7):\n• Sloping Site - Building on hillside\n• Soft Story - Weak ground floor\n• Out of Plane Setback - Upper floor extends beyond lower\n• Short Column - Partial-height columns\n\nMODERATE (-0.4):\n• In-Plane Setback - Floor area decreases at upper levels\n• Split Level - Floors at different elevations",
                                    "شدید (-0.7): ڈھلوان، نرم کہانی، باہر سیٹ بیک، مختصر کالم\nمعتدل (-0.4): اندرونی سیٹ بیک، سپلٹ لیول"
                                )
                            }
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))

                // Show severity badge if selected
                if (viewModel.formVerticalIrregularityType != "Nil") {
                    val isSevere = viewModel.formVerticalIrregularityType in RvsScoringConfig.SEVERE_VERTICAL_TYPES
                    val severityText = if (isSevere) "SEVERE (-0.7)" else "MODERATE (-0.4)"
                    val severityColor = if (isSevere) Color(0xFFEF4444) else Color(0xFFF97316)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isSevere) Color(0xFFFEF2F2) else Color(0xFFFFF7ED), shape = RoundedCornerShape(6.dp))
                            .border(1.dp, severityColor.copy(alpha = 0.3f), shape = RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, null, tint = severityColor, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(severityText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = severityColor)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                WrappingSelector(
                    options = RvsScoringConfig.ALL_VERTICAL_IRREGULARITY_OPTIONS,
                    selected = viewModel.formVerticalIrregularityType,
                    onSelected = { viewModel.formVerticalIrregularityType = it }
                )
            }

            // Plan Irregularity
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Plan Irregularity / ڈھانچے کی بے قاعدگی", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.Default.Info,
                        null,
                        tint = PrimaryBlue,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable {
                                triggerHelp(
                                    "Plan Irregularity",
                                    "If any plan irregularity is present:\n• RC Frame with Infill or CM buildings: -0.5\n• URM or Stone Masonry: -0.4\n\nAll types give the same modifier value based on building type. The specific type selected is used for documentation and photo purposes.",
                                    "اگر کوئی منصوبے کی بے قاعدگی موجود ہے تو RC Frame with Infill/CM کے لیے -0.5 اور URM/پتھر کے لیے -0.4 فیکٹر لاگو ہوگا۔"
                                )
                            }
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))

                // Show modifier value if selected
                if (viewModel.formPlanIrregularityType != "Nil") {
                    val modValue = RvsScoringConfig.getPlanIrregularityModifier(viewModel.formStructuralSystem)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFFF7ED), shape = RoundedCornerShape(6.dp))
                            .border(1.dp, Color(0xFFFCD34D).copy(alpha = 0.3f), shape = RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, null, tint = Color(0xFFF97316), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Modifier: $modValue (for ${viewModel.formStructuralSystem})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF97316))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                WrappingSelector(
                    options = RvsScoringConfig.ALL_PLAN_IRREGULARITY_OPTIONS,
                    selected = viewModel.formPlanIrregularityType,
                    onSelected = { viewModel.formPlanIrregularityType = it }
                )
            }

            // Soil Type
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Soil Classification / مٹی کی قسم", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.Default.Info,
                        null,
                        tint = PrimaryBlue,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable {
                                triggerHelp(
                                    "Soil Type Classification",
                                    "Soil Type A or B: +0.3 bonus (rock or stiff soil)\nSoil Type C, D, E, F: No modifier\n\nDir City research indicates Type B (Vs30 > 760 m/s).",
                                    "مٹی کی قسم A یا B (+0.3 بونس)۔ دیر سٹی ریسرچ ٹائپ B (Vs30 > 760 m/s) کی نشاندہی کرتی ہے۔"
                                )
                            }
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                RowSelector(
                    options = RvsScoringConfig.ALL_SOIL_TYPE_OPTIONS,
                    selected = viewModel.formSoilType,
                    onSelected = { viewModel.formSoilType = it }
                )

                // Soil bonus indicator
                if (viewModel.formSoilType == "A" || viewModel.formSoilType == "B") {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF0FDF4), shape = RoundedCornerShape(6.dp))
                            .border(1.dp, Color(0xFF22C55E).copy(alpha = 0.3f), shape = RoundedCornerShape(6.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Check, null, tint = Color(0xFF22C55E), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+0.3 Soil Type Bonus Applied", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                    }
                }
            }

            // Landslide Hazard Toggle
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Landslide Hazard? / لینڈ سلائیڈ کا خطرہ?", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Geologic landslide hazard present (-0.8)", fontSize = 11.sp, color = Color.Gray)
                }
                Switch(
                    checked = viewModel.formLandslidePresent,
                    onCheckedChange = { viewModel.formLandslidePresent = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFEF4444), checkedTrackColor = Color(0xFFFCA5A5))
                )
            }

            // Settlement (info-only)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Foundation Settlement? / زمین کا بیٹھنا?", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Visible cracking due to clay depression (info only)", fontSize = 11.sp, color = Color.Gray)
                }
                Switch(
                    checked = viewModel.formSettlementPresent,
                    onCheckedChange = { viewModel.formSettlementPresent = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryBlue)
                )
            }
        }
    }
}

// STEP 6 - Damage & Camera Photos
@Composable
fun Step6DamageObservationAndPhotos(
    viewModel: SeismoViewModel,
    triggerHelp: (String, String, String) -> Unit,
    onTriggerCamera: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("6. Damages & Photography / نقائص اور تصاویر", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                IconButton(onClick = {
                    triggerHelp(
                        "Structure Diagnostics & Photos",
                        "Photos and current visual cracks yield direct modifications to the safety performance multiplier parameters.",
                        "رپورٹ کو وزنی بنانے کے لیئے مختلف زاویوں سے بلڈنگ کی تصاویر کھینچ کر شامل کریں۔ تصاویر سپابیس کلاؤڈ سٹوریج پر جمع ہوں گی۔"
                    )
                }) {
                    Icon(Icons.Default.HelpOutline, null, tint = PrimaryBlue)
                }
            }

            Column {
                Text("Visual Structural Condition / ظاہری حالت", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                RowSelector(
                    options = listOf("Excellent", "Good", "Damaged", "Collapsed"),
                    selected = viewModel.formVisualCondition,
                    onSelected = { viewModel.formVisualCondition = it }
                )
            }

            // --- CAMERA PHOTO FEATURE: CATEGORIES LIST ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF1F5F9), shape = RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Camera Capture / عمارت کی تصاویر کھینچیں", 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 13.sp, 
                        color = PrimaryBlue
                    )
                    
                    // Photo Badge count
                    Box(
                        modifier = Modifier
                            .background(PrimaryBlue, shape = CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "${viewModel.formPhotosMap.size} Photos Captured", 
                            color = Color.White, 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 10.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                val categories = listOf("Front View", "Side View", "Cracks", "Roof", "Foundation")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.forEach { cat ->
                        val imageUrl = viewModel.formPhotosMap[cat]
                        val isCaptured = !imageUrl.isNullOrEmpty()
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White, shape = RoundedCornerShape(8.dp))
                                .border(1.dp, if (isCaptured) Color(0xFF22C55E) else Color(0xFFE2E8F0), shape = RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = cat,
                                    tint = if (isCaptured) Color(0xFF22C55E) else Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(cat, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    Text(
                                        if (isCaptured) "Saved to Cloud Stack ✓" else "Tap camera button to capture",
                                        fontSize = 10.sp,
                                        color = if (isCaptured) Color(0xFF15803D) else Color.Gray
                                    )
                                }
                            }
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isCaptured) {
                                    // Custom visual Thumbnail indicator using Coil AsyncImage
                                    coil.compose.AsyncImage(
                                        model = imageUrl,
                                        contentDescription = cat,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .border(1.dp, Color(0xFF22C55E), RoundedCornerShape(4.dp))
                                            .clickable { onTriggerCamera(cat) },
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                        error = androidx.compose.ui.res.painterResource(id = android.R.drawable.ic_menu_gallery)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconButton(
                                        onClick = { viewModel.removePhoto(cat) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Close, null, tint = Color.Red, modifier = Modifier.size(16.dp))
                                    }
                                } else {
                                    Button(
                                        onClick = { onTriggerCamera(cat) },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = ButtonDefaults.ContentPadding,
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("Camera", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }



            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = viewModel.formManualScore,
                onValueChange = { viewModel.formManualScore = it },
                label = { Text("Manual Score (Optional)") },
                placeholder = { Text("دستی اسکور (e.g. 1.25)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                )
            )

            OutlinedTextField(
                value = viewModel.formNotes,
                onValueChange = { viewModel.formNotes = it },
                label = { Text("Field Notes") },
                placeholder = { Text("مشاہدات (نوٹس)") },
                modifier = Modifier.fillMaxWidth().height(90.dp),
                shape = RoundedCornerShape(10.dp)
            )
        }
    }
}

@Composable
fun RowSelector(
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
    displayLabels: Map<String, String> = emptyMap()
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            val labelText = displayLabels[option] ?: option
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        color = if (isSelected) Color(0xFFEFF6FF) else Color.White,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isSelected) com.example.ui.theme.PrimaryBlue else Color(0xFFCBD5E1),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onSelected(option) }
                    .padding(vertical = 12.dp, horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelText,
                    fontSize = if (labelText.length > 12) 10.sp else 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) com.example.ui.theme.PrimaryBlue else Color(0xFF1E293B),
                    textAlign = TextAlign.Center,
                    lineHeight = 13.sp
                )
            }
        }
    }
}

@Composable
fun CustomToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, shape = RoundedCornerShape(8.dp))
            .border(1.3.dp, Color(0xFFE2E8F0), shape = RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155),
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

// Wrapping selector for options that won't fit in a single row
@Composable
fun WrappingSelector(
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    // Use a FlowRow-like approach using multiple rows
    val chunkedOptions = options.chunked(3)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        chunkedOptions.forEach { rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowOptions.forEach { option ->
                    val isSelected = option == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                color = if (isSelected) Color(0xFFEFF6FF) else Color.White,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (isSelected) PrimaryBlue else Color(0xFFE2E8F0),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onSelected(option) }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) PrimaryBlue else Color(0xFF334155),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                // Fill remaining space if last row has fewer items
                val remaining = 3 - rowOptions.size
                repeat(remaining) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
