package com.example.ui.screens

import androidx.compose.ui.graphics.Color

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.ui.SeismoViewModel
import com.example.ui.components.RiskBadge
import com.example.ui.components.ScoreGauge
import com.example.ui.components.SeismoCard
import com.example.util.PdfExportUtility
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viewModel: SeismoViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val survey = viewModel.selectedSurvey
    var zoomedPhotoUrl by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (survey == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Assessment not found.")
        }
        return
    }

    val photoUrls = remember(survey.photos_list) {
        survey.photos_list.split("|")
            .mapNotNull { entry ->
                val idx = entry.indexOf(":")
                if (idx != -1) entry.substring(idx + 1).trim().takeIf { it.isNotEmpty() } else null
            }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Assessment Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                },
                actions = {
                    IconButton(onClick = { PdfExportUtility.exportSurveyToPdf(context, viewModel) }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF")
                    }
                    IconButton(onClick = {
                        val shareText = "SeismoSafe Report: ${survey.building_name}\nScore: ${String.format(Locale.US, "%.2f", survey.final_score)} (${survey.risk_level})\n${survey.recommendation}"
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Report"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SeismoCard {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ScoreGauge(score = survey.final_score, riskLevel = survey.risk_level, size = 84.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        RiskBadge(riskLevel = survey.risk_level)
                        Text(
                            text = survey.building_name.ifEmpty { "Building #${survey.building_no}" },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Grade ${survey.damage_grade} • ${survey.created_at}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            SeismoCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Recommended Action", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(survey.recommendation, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 19.sp)
                }
            }

            SeismoCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Building & Location", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    DetailRow("Building ID", survey.building_no)
                    DetailRow("Occupancy", survey.occupancy)
                    DetailRow("Address", survey.address.ifEmpty { "—" })
                    DetailRow("Locality", survey.locality.ifEmpty { "—" })
                    DetailRow("Seismic Zone", survey.zone)
                    if (viewModel.isProMode) {
                        DetailRow("Hazard (Ss / S1)", "${String.format(Locale.US, "%.2f", survey.ss)}g / ${String.format(Locale.US, "%.2f", survey.s1)}g")
                    }
                }
            }

            SeismoCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Structural & Site", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    DetailRow("System", "${survey.structural_system} (${survey.structural_type})")
                    DetailRow("Year Built", survey.year_built.toString())
                    DetailRow("Stories", survey.number_of_stories.toString())
                    DetailRow("Soil Type", survey.soil_type)
                    DetailRow("Plan Irregularity", survey.plan_irregularities)
                    DetailRow("Vertical Irregularity", survey.vertical_irregularities)
                    DetailRow("Landslide Hazard", if (survey.landslide_present) "Yes" else "No")
                }
            }

            if (photoUrls.isNotEmpty()) {
                SeismoCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Photographic Evidence (${photoUrls.size})", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(photoUrls) { url ->
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Survey Photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { zoomedPhotoUrl = url }
                                )
                            }
                        }
                    }
                }
            }

            if (survey.notes.isNotBlank()) {
                SeismoCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Field Notes", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(survey.notes, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Assessment?") },
            text = { Text("This will permanently remove this assessment from local storage.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteSurvey(survey.id) { onNavigateBack() }
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (zoomedPhotoUrl != null) {
        Dialog(onDismissRequest = { zoomedPhotoUrl = null }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { zoomedPhotoUrl = null }
                    .padding(8.dp)
            ) {
                AsyncImage(
                    model = zoomedPhotoUrl,
                    contentDescription = "Zoomed Photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
