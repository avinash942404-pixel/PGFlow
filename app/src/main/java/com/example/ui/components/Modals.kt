package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BedEntity
import com.example.data.TenantEntity
import com.example.data.VacantBedOption
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PgTheme
import com.example.util.CurrencyUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTenantSheet(
    vacantBeds: List<VacantBedOption>,
    preselectedBed: VacantBedOption?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        phone: String,
        occupation: String,
        bed: VacantBedOption,
        monthlyRent: Int,
        securityDeposit: Int,
        joiningDate: String,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }
    var selectedBed by remember(preselectedBed, vacantBeds) {
        mutableStateOf(preselectedBed ?: vacantBeds.firstOrNull())
    }
    var rentText by remember(selectedBed) {
        mutableStateOf(selectedBed?.rentPerBed?.toString() ?: "")
    }
    var depositText by remember(selectedBed) {
        mutableStateOf(selectedBed?.rentPerBed?.toString() ?: "")
    }
    var joiningDate by remember { mutableStateOf(CurrencyUtils.todayIsoDate()) }
    var bedMenuExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Add New Tenant",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            if (vacantBeds.isEmpty()) {
                Text(
                    text = "All beds are currently occupied. Add a new room first before onboarding a tenant.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Close")
                }
            } else {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_tenant_name"),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it.filter { c -> c.isDigit() }.take(10) },
                    label = { Text("10-digit Mobile Number *") },
                    prefix = { Text("+91 ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_tenant_phone"),
                )
                OutlinedTextField(
                    value = occupation,
                    onValueChange = { occupation = it },
                    label = { Text("Occupation / College") },
                    placeholder = { Text("Software Engineer, Student...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                // Bed Dropdown Picker
                ExposedDropdownMenuBox(
                    expanded = bedMenuExpanded,
                    onExpandedChange = { bedMenuExpanded = it },
                ) {
                    OutlinedTextField(
                        value = selectedBed?.let {
                            "Room ${it.roomNumber} - Bed ${it.bedLabel} (${CurrencyUtils.formatINR(it.rentPerBed)}/mo)"
                        } ?: "Select a vacant bed",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assign Vacant Bed *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bedMenuExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = bedMenuExpanded,
                        onDismissRequest = { bedMenuExpanded = false },
                    ) {
                        vacantBeds.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text("Room ${option.roomNumber} • Bed ${option.bedLabel} (${CurrencyUtils.formatINR(option.rentPerBed)}/mo)")
                                },
                                onClick = {
                                    selectedBed = option
                                    rentText = option.rentPerBed.toString()
                                    depositText = option.rentPerBed.toString()
                                    bedMenuExpanded = false
                                },
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = rentText,
                        onValueChange = { rentText = it.filter { c -> c.isDigit() }.take(6) },
                        label = { Text("Rent (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = depositText,
                        onValueChange = { depositText = it.filter { c -> c.isDigit() }.take(6) },
                        label = { Text("Deposit (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                    )
                }

                OutlinedTextField(
                    value = joiningDate,
                    onValueChange = { joiningDate = it },
                    label = { Text("Joining Date (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                val canSave = name.isNotBlank() && phone.length == 10 && selectedBed != null
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val bed = selectedBed ?: return@Button
                            val rent = rentText.toIntOrNull() ?: bed.rentPerBed
                            val deposit = depositText.toIntOrNull() ?: rent
                            onSave(name, phone, occupation, bed, rent, deposit, joiningDate)
                        },
                        enabled = canSave,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_add_tenant"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Add Tenant")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRoomSheet(
    onDismiss: () -> Unit,
    onSave: (floor: String, number: String, type: String, rentPerBed: Int, bedCount: Int) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val floors = listOf("Ground Floor", "1st Floor", "2nd Floor", "3rd Floor", "4th Floor")
    val roomTypes = listOf(
        "Single Private (AC)",
        "Double Sharing (AC)",
        "Double Sharing (Cooler)",
        "Triple Sharing (Non-AC)",
        "Triple Sharing (AC)",
    )

    var floor by remember { mutableStateOf("1st Floor") }
    var number by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Double Sharing (AC)") }
    var rentText by remember { mutableStateOf("8500") }
    var bedCount by remember { mutableIntStateOf(2) }
    var floorExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Add New Room",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(
                    expanded = floorExpanded,
                    onExpandedChange = { floorExpanded = it },
                    modifier = Modifier.weight(1f),
                ) {
                    OutlinedTextField(
                        value = floor,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Floor") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = floorExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = floorExpanded,
                        onDismissRequest = { floorExpanded = false },
                    ) {
                        floors.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    floor = option
                                    floorExpanded = false
                                },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = number,
                    onValueChange = { number = it.take(6) },
                    label = { Text("Room No *") },
                    placeholder = { Text("302") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("add_room_number"),
                )
            }

            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = { typeExpanded = it },
            ) {
                OutlinedTextField(
                    value = type,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Room Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                )
                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false },
                ) {
                    roomTypes.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                type = option
                                typeExpanded = false
                            },
                        )
                    }
                }
            }

            OutlinedTextField(
                value = rentText,
                onValueChange = { rentText = it.filter { c -> c.isDigit() }.take(6) },
                label = { Text("Rent per Bed (₹)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = "Number of Beds",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                (1..4).forEachIndexed { idx, count ->
                    SegmentedButton(
                        selected = bedCount == count,
                        onClick = { bedCount = count },
                        shape = SegmentedButtonDefaults.itemShape(idx, 4),
                        label = { Text("$count Bed${if (count > 1) "s" else ""}") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        onSave(floor, number, type, rentText.toIntOrNull() ?: 7500, bedCount)
                    },
                    enabled = number.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("confirm_add_room"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Create Room")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddComplaintSheet(
    roomNumbers: List<String>,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        category: String,
        roomNumber: String,
        tenantName: String,
        priority: String,
        description: String,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val categories = listOf("WiFi", "Plumbing", "AC", "Food", "Electricity", "Cleaning")
    val priorities = listOf("High", "Medium", "Low")

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("WiFi") }
    var roomNumber by remember { mutableStateOf(roomNumbers.firstOrNull() ?: "101") }
    var tenantName by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var description by remember { mutableStateOf("") }
    var roomExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Log Maintenance Issue",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Issue Title *") },
                placeholder = { Text("e.g., Geyser not heating water") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_complaint_title"),
            )

            Text(
                text = "Category",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(
                    expanded = roomExpanded,
                    onExpandedChange = { roomExpanded = it },
                    modifier = Modifier.weight(0.8f),
                ) {
                    OutlinedTextField(
                        value = "Room $roomNumber",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Room") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roomExpanded) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                    )
                    ExposedDropdownMenu(
                        expanded = roomExpanded,
                        onDismissRequest = { roomExpanded = false },
                    ) {
                        roomNumbers.forEach { num ->
                            DropdownMenuItem(
                                text = { Text("Room $num") },
                                onClick = {
                                    roomNumber = num
                                    roomExpanded = false
                                },
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = tenantName,
                    onValueChange = { tenantName = it },
                    label = { Text("Reported By") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.2f),
                )
            }

            Text(
                text = "Priority",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                priorities.forEachIndexed { idx, p ->
                    SegmentedButton(
                        selected = priority == p,
                        onClick = { priority = p },
                        shape = SegmentedButtonDefaults.itemShape(idx, priorities.size),
                        label = { Text(p) },
                    )
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Details") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        onSave(title, category, roomNumber, tenantName, priority, description)
                    },
                    enabled = title.isNotBlank(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("confirm_add_complaint"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("Log Ticket")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantDetailSheet(
    tenant: TenantEntity,
    bed: BedEntity?,
    onDismiss: () -> Unit,
    onSetRentStatus: (String) -> Unit,
    onToggleNotice: (BedEntity) -> Unit,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onVacate: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = PgTheme.semantic
    val totalDue = tenant.monthlyRent + tenant.electricityBill
    var confirmVacate by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                TenantAvatar(name = tenant.name, size = 54.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tenant.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${tenant.occupation} • +91 ${tenant.phone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                StatusBadge(status = bed?.status ?: "occupied")
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    DetailMetric("Room / Bed", "${tenant.roomNumber} - ${tenant.bedLabel}")
                    DetailMetric("Monthly Rent", CurrencyUtils.formatINR(tenant.monthlyRent))
                    DetailMetric("Deposit", CurrencyUtils.formatINR(tenant.securityDeposit))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Call")
                }
                Button(
                    onClick = onWhatsApp,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.whatsapp,
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Remind (${CurrencyUtils.formatINR(totalDue)})")
                }
            }

            Text(
                text = "Rent Status",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val statuses = listOf("Paid", "Pending", "Overdue")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                statuses.forEachIndexed { idx, s ->
                    SegmentedButton(
                        selected = tenant.rentStatus == s,
                        onClick = { onSetRentStatus(s) },
                        shape = SegmentedButtonDefaults.itemShape(idx, statuses.size),
                        label = { Text(s) },
                    )
                }
            }

            if (bed != null) {
                OutlinedButton(
                    onClick = { onToggleNotice(bed) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, semantic.warningBorder),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = semantic.warning,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (bed.status == "notice") "Cancel Notice Period" else "Mark On Notice Period",
                        color = semantic.warning,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (!confirmVacate) {
                TextButton(
                    onClick = { confirmVacate = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Logout,
                        contentDescription = null,
                        tint = semantic.danger,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Vacate Bed & Check Out Tenant", color = semantic.danger)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = { confirmVacate = false },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Keep")
                    }
                    Button(
                        onClick = onVacate,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = semantic.danger,
                            contentColor = Color.White,
                        ),
                    ) {
                        Text("Confirm Vacate")
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailMetric(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
