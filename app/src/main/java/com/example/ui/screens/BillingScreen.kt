package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.TenantEntity
import com.example.ui.PgUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.TenantAvatar
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PgTheme
import com.example.util.CurrencyUtils

@Composable
fun BillingScreen(
    uiState: PgUiState,
    onSetRentStatus: (TenantEntity, String) -> Unit,
    onUpdateElectricity: (TenantEntity, Int) -> Unit,
    onWhatsAppReminder: (TenantEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stats = uiState.stats
    val semantic = PgTheme.semantic
    var filter by remember { mutableStateOf("All") }

    val filteredTenants = remember(uiState.tenants, filter) {
        if (filter == "All") uiState.tenants else uiState.tenants.filter { it.rentStatus == filter }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("billing_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Collection Summary Banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, semantic.cardBorder),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "Collected (Dec 2026)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = CurrencyUtils.formatINR(stats.monthlyCollected),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = semantic.success,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Pending + Overdue",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = CurrencyUtils.formatINR(stats.pendingDues),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = if (stats.pendingDues > 0) semantic.danger else semantic.success,
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (stats.collectionRate / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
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
                            text = "${stats.collectionRate}% collected of ${CurrencyUtils.formatINR(stats.totalExpected)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Bolt,
                                contentDescription = null,
                                tint = semantic.info,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = CurrencyUtils.formatINR(stats.totalElectricity),
                                style = MaterialTheme.typography.labelMedium,
                                color = semantic.info,
                            )
                        }
                    }
                }
            }
        }

        // Filter Chips
        item {
            val filters = listOf("All", "Pending", "Overdue", "Paid")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    FilterChip(
                        selected = filter == f,
                        onClick = { filter = f },
                        label = { Text(f) },
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }
        }

        if (filteredTenants.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Outlined.ReceiptLong,
                    title = "All clear here",
                    message = "No billing records match the selected status filter.",
                )
            }
        } else {
            items(filteredTenants, key = { it.id }) { tenant ->
                BillingTenantCard(
                    tenant = tenant,
                    onSetStatus = { status -> onSetRentStatus(tenant, status) },
                    onSaveElectricity = { amount -> onUpdateElectricity(tenant, amount) },
                    onWhatsApp = { onWhatsAppReminder(tenant) },
                )
            }
        }
    }
}

@Composable
private fun BillingTenantCard(
    tenant: TenantEntity,
    onSetStatus: (String) -> Unit,
    onSaveElectricity: (Int) -> Unit,
    onWhatsApp: () -> Unit,
) {
    val semantic = PgTheme.semantic
    var electricityText by remember(tenant.id, tenant.electricityBill) {
        mutableStateOf(tenant.electricityBill.toString())
    }
    val parsedElectricity = electricityText.toIntOrNull() ?: tenant.electricityBill
    val isDirty = parsedElectricity != tenant.electricityBill
    val totalDue = tenant.monthlyRent + parsedElectricity

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("billing_card_${tenant.id}"),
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
                    modifier = Modifier.weight(1f),
                ) {
                    TenantAvatar(name = tenant.name, size = 40.dp)
                    Column {
                        Text(
                            text = tenant.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Room ${tenant.roomNumber} • Bed ${tenant.bedLabel} • Rent ${CurrencyUtils.formatINR(tenant.monthlyRent)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Total",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = CurrencyUtils.formatINR(totalDue),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (tenant.rentStatus == "Paid") semantic.success else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Inline Editable Electricity Bill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = electricityText,
                    onValueChange = { input ->
                        electricityText = input.filter { it.isDigit() }.take(6)
                    },
                    label = { Text("Electricity Bill (₹)") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = null,
                            tint = semantic.info,
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("electricity_input_${tenant.id}"),
                )
                FilledTonalIconButton(
                    onClick = { onSaveElectricity(parsedElectricity.coerceAtLeast(0)) },
                    enabled = isDirty,
                    modifier = Modifier.testTag("save_electricity_${tenant.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "Save electricity bill",
                    )
                }
            }

            // Status Segmented Control
            val options = listOf("Paid", "Pending", "Overdue")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                options.forEachIndexed { index, status ->
                    SegmentedButton(
                        selected = tenant.rentStatus == status,
                        onClick = { onSetStatus(status) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                        label = {
                            Text(
                                text = status,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                            )
                        },
                        modifier = Modifier.testTag("billing_status_${tenant.id}_${status.lowercase()}"),
                    )
                }
            }

            // WhatsApp Reminder Button
            Button(
                onClick = onWhatsApp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("whatsapp_btn_${tenant.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = semantic.whatsapp,
                    contentColor = androidx.compose.ui.graphics.Color.White,
                ),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Chat,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Send WhatsApp Reminder (${CurrencyUtils.formatINR(totalDue)})",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
