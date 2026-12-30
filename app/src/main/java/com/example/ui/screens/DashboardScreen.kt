package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ComplaintEntity
import com.example.data.VacantBedOption
import com.example.ui.PgTab
import com.example.ui.PgUiState
import com.example.ui.components.KpiCard
import com.example.ui.components.OccupancyGauge
import com.example.ui.components.PriorityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PgTheme
import com.example.util.CurrencyUtils

@Composable
fun DashboardScreen(
    uiState: PgUiState,
    onNavigate: (PgTab) -> Unit,
    onAddTenantClick: (VacantBedOption?) -> Unit,
    onAddRoomClick: () -> Unit,
    onAddComplaintClick: () -> Unit,
    onCycleComplaintStatus: (ComplaintEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stats = uiState.stats
    val semantic = PgTheme.semantic
    val openIssues = uiState.complaints.filter { it.status != "Resolved" }.take(3)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Hero Banner Card
        item {
            HeroOverviewCard(
                occupancyRate = stats.occupancyRate,
                occupiedCount = stats.occupiedBeds + stats.noticeBeds,
                totalBeds = stats.totalBeds,
                vacantBeds = stats.vacantBeds,
                onAddTenantClick = { onAddTenantClick(null) },
            )
        }

        // Quick Actions Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickActionTile(
                    label = "Add Tenant",
                    icon = Icons.Outlined.PersonAdd,
                    tint = MaterialTheme.colorScheme.primary,
                    bg = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_tenant"),
                    onClick = { onAddTenantClick(null) },
                )
                QuickActionTile(
                    label = "Add Room",
                    icon = Icons.Outlined.MeetingRoom,
                    tint = semantic.info,
                    bg = semantic.infoContainer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_room"),
                    onClick = onAddRoomClick,
                )
                QuickActionTile(
                    label = "Log Issue",
                    icon = Icons.Outlined.Build,
                    tint = semantic.warning,
                    bg = semantic.warningContainer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_complaint"),
                    onClick = onAddComplaintClick,
                )
                QuickActionTile(
                    label = "Collect Rent",
                    icon = Icons.Outlined.ReceiptLong,
                    tint = semantic.success,
                    bg = semantic.successContainer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_collect_rent"),
                    onClick = { onNavigate(PgTab.BILLING) },
                )
            }
        }

        // KPI Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    KpiCard(
                        title = "Collected",
                        value = CurrencyUtils.formatINR(stats.monthlyCollected),
                        subtitle = "${stats.collectionRate}% of monthly target",
                        icon = Icons.Outlined.AccountBalanceWallet,
                        iconTint = semantic.success,
                        iconBg = semantic.successContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_collected"),
                        onClick = { onNavigate(PgTab.BILLING) },
                    )
                    KpiCard(
                        title = "Pending Dues",
                        value = CurrencyUtils.formatINR(stats.pendingDues),
                        subtitle = if (stats.overdueDues > 0) {
                            "${CurrencyUtils.formatINR(stats.overdueDues)} overdue"
                        } else {
                            "No overdue rent"
                        },
                        icon = Icons.Outlined.Schedule,
                        iconTint = if (stats.overdueDues > 0) semantic.danger else semantic.warning,
                        iconBg = if (stats.overdueDues > 0) semantic.dangerContainer else semantic.warningContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_pending"),
                        onClick = { onNavigate(PgTab.BILLING) },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    KpiCard(
                        title = "Beds Filled",
                        value = "${stats.occupiedBeds + stats.noticeBeds}/${stats.totalBeds}",
                        subtitle = "${stats.vacantBeds} vacant • ${stats.noticeBeds} notice",
                        icon = Icons.Outlined.Bed,
                        iconTint = MaterialTheme.colorScheme.primary,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_beds"),
                        onClick = { onNavigate(PgTab.ROOMS) },
                    )
                    KpiCard(
                        title = "Open Issues",
                        value = stats.openComplaints.toString(),
                        subtitle = if (stats.openComplaints == 0) "All resolved" else "Needs attention",
                        icon = Icons.Outlined.WarningAmber,
                        iconTint = if (stats.openComplaints > 0) semantic.danger else semantic.success,
                        iconBg = if (stats.openComplaints > 0) semantic.dangerContainer else semantic.successContainer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_issues"),
                        onClick = { onNavigate(PgTab.COMPLAINTS) },
                    )
                }
            }
        }

        // Collection Progress Summary
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, semantic.cardBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.TrendingUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "December Rent Progress",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = "${stats.collectionRate}%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    LinearProgressIndicator(
                        progress = { (stats.collectionRate / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = semantic.success,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Target: ${CurrencyUtils.formatINR(stats.totalExpected)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Electricity: ${CurrencyUtils.formatINR(stats.totalElectricity)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = semantic.info,
                        )
                    }
                }
            }
        }

        // Vacant Beds Ready for Move-in
        if (uiState.vacantBedOptions.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Vacant Beds Ready",
                        actionLabel = "All Rooms",
                        onActionClick = { onNavigate(PgTab.ROOMS) },
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(uiState.vacantBedOptions, key = { it.bedId }) { option ->
                            Surface(
                                onClick = { onAddTenantClick(option) },
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, semantic.successBorder),
                                modifier = Modifier.width(172.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Room ${option.roomNumber} • ${option.bedLabel}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(semantic.success),
                                        )
                                    }
                                    Text(
                                        text = option.roomType,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${CurrencyUtils.formatINR(option.rentPerBed)}/mo",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = OutfitFontFamily,
                                            ),
                                            color = semantic.success,
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Assign tenant",
                                            tint = semantic.success,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Open Issues Preview
        if (openIssues.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Active Complaints",
                    actionLabel = "View All",
                    onActionClick = { onNavigate(PgTab.COMPLAINTS) },
                )
            }
            items(openIssues, key = { it.id }) { issue ->
                Surface(
                    onClick = { onCycleComplaintStatus(issue) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, semantic.cardBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                PriorityBadge(priority = issue.priority)
                                Text(
                                    text = "Room ${issue.roomNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = issue.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${issue.tenantName} • ${issue.category}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge(status = issue.status)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun HeroOverviewCard(
    occupancyRate: Int,
    occupiedCount: Int,
    totalBeds: Int,
    vacantBeds: Int,
    onAddTenantClick: () -> Unit,
) {
    val semantic = PgTheme.semantic
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_pg_hero_1798654827923)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(184.dp)
            .clip(MaterialTheme.shapes.extraLarge),
    ) {
        AsyncImage(
            model = R.drawable.img_pg_hero_1798654827923,
            contentDescription = stringResource(R.string.cd_hero_banner),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            semantic.heroScrimStart,
                            semantic.heroScrimEnd,
                            Color(0x55312E81),
                        ),
                    ),
                ),
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.18f),
                ) {
                    Text(
                        text = stringResource(R.string.dashboard_subtitle),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.property_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
                Text(
                    text = "$occupiedCount of $totalBeds beds occupied • $vacantBeds vacant",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onAddTenantClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("hero_add_tenant_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_add_tenant),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            OccupancyGauge(
                percent = occupancyRate,
                trackColor = Color.White.copy(alpha = 0.25f),
                progressColor = Color(0xFF34D399),
                textColor = Color.White,
                size = 82.dp,
                strokeWidth = 9.dp,
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = PgTheme.semantic
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
