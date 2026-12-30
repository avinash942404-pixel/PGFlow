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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WindPower
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BedEntity
import com.example.data.RoomWithBeds
import com.example.data.TenantEntity
import com.example.data.VacantBedOption
import com.example.ui.PgUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PgTheme
import com.example.util.CurrencyUtils

@Composable
fun RoomsScreen(
    uiState: PgUiState,
    onVacantBedClick: (VacantBedOption) -> Unit,
    onOccupiedBedClick: (BedEntity, TenantEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = PgTheme.semantic
    var statusFilter by remember { mutableStateOf("all") }

    val filteredFloors = remember(uiState.floors, statusFilter) {
        if (statusFilter == "all") {
            uiState.floors
        } else {
            uiState.floors.mapNotNull { (floor, rooms) ->
                val matching = rooms.filter { rwb -> rwb.beds.any { it.status == statusFilter } }
                if (matching.isEmpty()) null else floor to matching
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("rooms_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Legend / Filter Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LegendChip(
                    label = "All (${uiState.stats.totalBeds})",
                    selected = statusFilter == "all",
                    dotColor = MaterialTheme.colorScheme.primary,
                    onClick = { statusFilter = "all" },
                )
                LegendChip(
                    label = "Occupied (${uiState.stats.occupiedBeds})",
                    selected = statusFilter == "occupied",
                    dotColor = semantic.occupied,
                    onClick = { statusFilter = "occupied" },
                )
                LegendChip(
                    label = "Vacant (${uiState.stats.vacantBeds})",
                    selected = statusFilter == "vacant",
                    dotColor = semantic.success,
                    onClick = { statusFilter = "vacant" },
                )
                LegendChip(
                    label = "Notice (${uiState.stats.noticeBeds})",
                    selected = statusFilter == "notice",
                    dotColor = semantic.warning,
                    onClick = { statusFilter = "notice" },
                )
            }
        }

        if (filteredFloors.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Outlined.MeetingRoom,
                    title = "No matching rooms",
                    message = "Try switching the bed status filter or add a new room.",
                )
            }
        } else {
            filteredFloors.forEach { (floorName, rooms) ->
                item(key = "header_$floorName") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = floorName,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${rooms.size} room${if (rooms.size == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(rooms, key = { it.room.id }) { roomWithBeds ->
                    RoomCard(
                        roomWithBeds = roomWithBeds,
                        tenantsById = uiState.tenantsById,
                        onVacantBedClick = onVacantBedClick,
                        onOccupiedBedClick = onOccupiedBedClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendChip(
    label: String,
    selected: Boolean,
    dotColor: Color,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                softWrap = false,
            )
        },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
        },
        shape = RoundedCornerShape(999.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    )
}

@Composable
private fun RoomCard(
    roomWithBeds: RoomWithBeds,
    tenantsById: Map<String, TenantEntity>,
    onVacantBedClick: (VacantBedOption) -> Unit,
    onOccupiedBedClick: (BedEntity, TenantEntity) -> Unit,
) {
    val room = roomWithBeds.room
    val semantic = PgTheme.semantic
    val isAc = room.type.contains("AC", ignoreCase = true) && !room.type.contains("Non-AC", ignoreCase = true)
    val isCooler = room.type.contains("Cooler", ignoreCase = true)
    val vacantCount = roomWithBeds.beds.count { it.status == "vacant" }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("room_card_${room.number}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = room.number,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Room ${room.number}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (isAc || isCooler) {
                                Icon(
                                    imageVector = if (isAc) Icons.Outlined.AcUnit else Icons.Outlined.WindPower,
                                    contentDescription = null,
                                    tint = semantic.info,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                            Text(
                                text = room.type,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${CurrencyUtils.formatINR(room.rentPerBed)}/bed",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (vacantCount > 0) "$vacantCount vacant" else "Full",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (vacantCount > 0) semantic.success else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Bed Tiles
            val chunkedBeds = roomWithBeds.beds.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                chunkedBeds.forEach { rowBeds ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowBeds.forEach { bed ->
                            val tenant = bed.tenantId?.let { tenantsById[it] }
                            BedTile(
                                bed = bed,
                                tenant = tenant,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (bed.status == "vacant") {
                                        onVacantBedClick(
                                            VacantBedOption(
                                                roomId = room.id,
                                                bedId = bed.id,
                                                roomNumber = room.number,
                                                bedLabel = bed.label,
                                                floor = room.floor,
                                                roomType = room.type,
                                                rentPerBed = room.rentPerBed,
                                            ),
                                        )
                                    } else if (tenant != null) {
                                        onOccupiedBedClick(bed, tenant)
                                    }
                                },
                            )
                        }
                        if (rowBeds.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BedTile(
    bed: BedEntity,
    tenant: TenantEntity?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val semantic = PgTheme.semantic
    val (bg, border, accent) = when (bed.status) {
        "vacant" -> Triple(semantic.successContainer, semantic.successBorder, semantic.success)
        "notice" -> Triple(semantic.warningContainer, semantic.warningBorder, semantic.warning)
        else -> Triple(semantic.occupiedContainer, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), semantic.occupied)
    }

    Surface(
        onClick = onClick,
        modifier = modifier.testTag("bed_tile_${bed.id}"),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = when (bed.status) {
                        "vacant" -> Icons.Outlined.Add
                        "occupied" -> Icons.Outlined.Person
                        else -> Icons.Outlined.Bed
                    },
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bed ${bed.label}",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                )
                Text(
                    text = when {
                        bed.status == "vacant" -> "Tap to assign"
                        tenant != null -> tenant.name.substringBefore(" ")
                        else -> bed.status.replaceFirstChar { it.uppercase() }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
