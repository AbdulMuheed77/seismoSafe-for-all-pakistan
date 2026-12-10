package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SurveyEntity
import com.example.ui.SeismoViewModel
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassMeshBackground
import com.example.ui.components.RiskBadge
import com.example.ui.components.SeismoBottomNavBar
import com.example.ui.components.SeismoCard
import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: SeismoViewModel,
    onNavigateToNewSurvey: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val surveys by viewModel.surveys.collectAsState()
    var showGuideDialog by remember { mutableStateOf(false) }

    val totalCount = surveys.size
    val criticalCount = surveys.count { it.risk_level.equals("Critical", ignoreCase = true) }
    val highCount = surveys.count { it.risk_level.equals("High", ignoreCase = true) }
    val mediumCount = surveys.count { it.risk_level.equals("Medium", ignoreCase = true) }

    GlassMeshBackground {
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            SeismoBottomNavBar(
                currentRoute = "dashboard",
                onNavigate = { route ->
                    when (route) {
                        "history" -> {
                            viewModel.setRiskFilter("All")
                            onNavigateToHistory()
                        }
                        "profile" -> onNavigateToProfile()
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SeismoSafe",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = if (viewModel.isProMode) "Engineer Mode • FEMA P-154" else "Public Mode • Guided Screening",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(onClick = { showGuideDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                            contentDescription = "How to Use",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { onNavigateToProfile() },
                        contentAlignment = Alignment.Center
                    ) {
                        val initials = viewModel.userName
                            .split(" ")
                            .take(2)
                            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                            .joinToString("")
                            .ifEmpty { "SS" }
                        Text(
                            text = initials,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Primary CTA Card (Stitch v5 Liquid Glass Blue Gradient Hero)
            Card(
                onClick = onNavigateToNewSurvey,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF3978E8), Color(0xFF1D4ED8))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "FEMA P-154 & BCP-2021",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Start new assessment",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Screen a building in guided RVS steps",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                lineHeight = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(TrustBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Start Assessment",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    }
                }
            }

            if (viewModel.hasDraft) {
                OutlinedButton(
                    onClick = {
                        viewModel.loadDraft()
                        onNavigateToNewSurvey()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Resume Saved Draft", fontWeight = FontWeight.SemiBold)
                }
            }

            // Portfolio Summary Card
            SeismoCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Assessment Summary",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$totalCount Total",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RiskStatChip(
                            label = "Critical",
                            count = criticalCount,
                            accent = RiskCritical,
                            container = RiskCriticalLight,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.setRiskFilter("Critical")
                                onNavigateToHistory()
                            }
                        )
                        RiskStatChip(
                            label = "High",
                            count = highCount,
                            accent = RiskHigh,
                            container = RiskHighLight,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.setRiskFilter("High")
                                onNavigateToHistory()
                            }
                        )
                        RiskStatChip(
                            label = "Medium",
                            count = mediumCount,
                            accent = RiskMedium,
                            container = RiskMediumLight,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                viewModel.setRiskFilter("Medium")
                                onNavigateToHistory()
                            }
                        )
                    }
                }
            }

            // Recent Assessments
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Assessments",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = {
                    viewModel.setRiskFilter("All")
                    onNavigateToHistory()
                }) {
                    Text("View All", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (surveys.isEmpty()) {
                SeismoCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No assessments yet",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap 'New Building Assessment' above to run your first seismic screening.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                surveys.take(3).forEach { survey ->
                    RecentSurveyCard(
                        survey = survey,
                        onClick = {
                            viewModel.setRiskFilter("All")
                            onNavigateToHistory()
                        }
                    )
                }
            }
        }
    }

    if (showGuideDialog) {
        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            title = { Text("How SeismoSafe Works", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. Building Info: Enter name, address, and occupancy.", fontSize = 13.sp)
                    Text("2. Location & Hazard: Capture GPS or select seismic zone.", fontSize = 13.sp)
                    Text("3. Dimensions: Record stories, year built, and area.", fontSize = 13.sp)
                    Text("4. Structural System: Select framing & material type.", fontSize = 13.sp)
                    Text("5. Site & Irregularities: Note soil type and visible irregularities.", fontSize = 13.sp)
                    Text("6. Photos & Notes: Attach evidence and calculate RVS score.", fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showGuideDialog = false }) {
                    Text("Got it")
                }
            }
        )
    }
    }
}

@Composable
private fun RiskStatChip(
    label: String,
    count: Int,
    accent: Color,
    container: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(container)
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count.toString(),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = accent
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = accent
        )
    }
}

@Composable
private fun RecentSurveyCard(
    survey: SurveyEntity,
    onClick: () -> Unit
) {
    SeismoCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = survey.building_name.ifEmpty { "Building #${survey.building_no}" },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${survey.structural_system} • ${survey.locality.ifEmpty { survey.zone }}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                RiskBadge(riskLevel = survey.risk_level)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Score: ${String.format(Locale.US, "%.2f", survey.final_score)}",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
