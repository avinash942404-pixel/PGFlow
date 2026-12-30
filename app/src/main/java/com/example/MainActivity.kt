package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BedEntity
import com.example.data.PgDatabase
import com.example.data.PgRepository
import com.example.data.TenantEntity
import com.example.data.VacantBedOption
import com.example.ui.PgTab
import com.example.ui.PgViewModel
import com.example.ui.components.AddComplaintSheet
import com.example.ui.components.AddRoomSheet
import com.example.ui.components.AddTenantSheet
import com.example.ui.components.TenantDetailSheet
import com.example.ui.screens.BillingScreen
import com.example.ui.screens.ComplaintsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.RoomsScreen
import com.example.ui.screens.TenantsScreen
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PGFlowTheme
import com.example.util.CurrencyUtils
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = PgDatabase.getInstance(applicationContext)
        val repository = PgRepository(db.pgDao())
        val factory = PgViewModel.Factory(repository)

        setContent {
            PGFlowTheme {
                val vm: PgViewModel = viewModel(factory = factory)
                PGFlowApp(viewModel = vm)
            }
        }
    }
}

private data class NavDestination(
    val tab: PgTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val navDestinations = listOf(
    NavDestination(PgTab.DASHBOARD, R.string.nav_dashboard, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavDestination(PgTab.ROOMS, R.string.nav_rooms, Icons.Filled.Bed, Icons.Outlined.Bed),
    NavDestination(PgTab.TENANTS, R.string.nav_tenants, Icons.Filled.People, Icons.Outlined.People),
    NavDestination(PgTab.BILLING, R.string.nav_billing, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    NavDestination(PgTab.COMPLAINTS, R.string.nav_complaints, Icons.Filled.Build, Icons.Outlined.Build),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PGFlowApp(viewModel: PgViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(PgTab.DASHBOARD) }
    var showAddTenant by remember { mutableStateOf(false) }
    var preselectedBed by remember { mutableStateOf<VacantBedOption?>(null) }
    var showAddRoom by remember { mutableStateOf(false) }
    var showAddComplaint by remember { mutableStateOf(false) }
    var inspectedTenant by remember { mutableStateOf<TenantEntity?>(null) }
    var inspectedBed by remember { mutableStateOf<BedEntity?>(null) }

    BackHandler(enabled = activeTab != PgTab.DASHBOARD) {
        activeTab = PgTab.DASHBOARD
    }

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    val openWhatsApp: (TenantEntity) -> Unit = { tenant ->
        val ok = CurrencyUtils.openWhatsApp(context, tenant)
        if (!ok) {
            showMessage(context.getString(R.string.error_no_app_whatsapp))
        }
    }

    val openDialer: (TenantEntity) -> Unit = { tenant ->
        val ok = CurrencyUtils.openDialer(context, tenant.phone)
        if (!ok) {
            showMessage(context.getString(R.string.error_no_app_dialer))
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Apartment,
                                    contentDescription = stringResource(R.string.app_name),
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = stringResource(R.string.property_location),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    },
                )
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = activeTab == dest.tab
                            val badgeCount = if (dest.tab == PgTab.COMPLAINTS) uiState.stats.openComplaints else 0
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = dest.tab },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge { Text(badgeCount.toString()) }
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                    )
                                },
                                modifier = Modifier.testTag("nav_${dest.tab.route}"),
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                when (activeTab) {
                    PgTab.ROOMS -> ExtendedFloatingActionButton(
                        onClick = { showAddRoom = true },
                        icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.action_add_room)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_room"),
                    )

                    PgTab.TENANTS -> ExtendedFloatingActionButton(
                        onClick = {
                            preselectedBed = null
                            showAddTenant = true
                        },
                        icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.action_add_tenant)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_tenant"),
                    )

                    PgTab.COMPLAINTS -> ExtendedFloatingActionButton(
                        onClick = { showAddComplaint = true },
                        icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.action_add_complaint)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("fab_add_complaint"),
                    )

                    else -> Unit
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.size(12.dp))
                        navDestinations.forEach { dest ->
                            val selected = activeTab == dest.tab
                            val badgeCount = if (dest.tab == PgTab.COMPLAINTS) uiState.stats.openComplaints else 0
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = dest.tab },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge { Text(badgeCount.toString()) }
                                            }
                                        },
                                    ) {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    }
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                        )
                    } else {
                        val contentModifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 960.dp)

                        when (activeTab) {
                            PgTab.DASHBOARD -> DashboardScreen(
                                uiState = uiState,
                                onNavigate = { activeTab = it },
                                onAddTenantClick = { bed ->
                                    preselectedBed = bed
                                    showAddTenant = true
                                },
                                onAddRoomClick = { showAddRoom = true },
                                onAddComplaintClick = { showAddComplaint = true },
                                onCycleComplaintStatus = { viewModel.cycleComplaintStatus(it) },
                                modifier = contentModifier,
                            )

                            PgTab.ROOMS -> RoomsScreen(
                                uiState = uiState,
                                onVacantBedClick = { bedOption ->
                                    preselectedBed = bedOption
                                    showAddTenant = true
                                },
                                onOccupiedBedClick = { bed, tenant ->
                                    inspectedBed = bed
                                    inspectedTenant = tenant
                                },
                                modifier = contentModifier,
                            )

                            PgTab.TENANTS -> TenantsScreen(
                                uiState = uiState,
                                onToggleRentStatus = { tenant ->
                                    viewModel.toggleRentStatus(tenant)
                                    showMessage("${tenant.name} marked ${if (tenant.rentStatus == "Paid") "Pending" else "Paid"}")
                                },
                                onCallTenant = openDialer,
                                onWhatsAppTenant = openWhatsApp,
                                onTenantClick = { tenant ->
                                    val matchingBed = uiState.rooms
                                        .flatMap { it.beds }
                                        .firstOrNull { it.id == tenant.bedId }
                                    inspectedBed = matchingBed
                                    inspectedTenant = tenant
                                },
                                modifier = contentModifier,
                            )

                            PgTab.BILLING -> BillingScreen(
                                uiState = uiState,
                                onSetRentStatus = { tenant, status ->
                                    viewModel.setRentStatus(tenant.id, status)
                                    showMessage("${tenant.name}'s rent marked $status")
                                },
                                onUpdateElectricity = { tenant, amount ->
                                    viewModel.updateElectricityBill(tenant.id, amount)
                                    showMessage("Updated electricity bill for ${tenant.name}")
                                },
                                onWhatsAppReminder = openWhatsApp,
                                modifier = contentModifier,
                            )

                            PgTab.COMPLAINTS -> ComplaintsScreen(
                                uiState = uiState,
                                onCycleStatus = { viewModel.cycleComplaintStatus(it) },
                                onDeleteComplaint = {
                                    viewModel.deleteComplaint(it.id)
                                    showMessage("Complaint removed")
                                },
                                modifier = contentModifier,
                            )
                        }
                    }
                }
            }
        }
    }

    // Bottom Sheets
    if (showAddTenant) {
        AddTenantSheet(
            vacantBeds = uiState.vacantBedOptions,
            preselectedBed = preselectedBed,
            onDismiss = {
                showAddTenant = false
                preselectedBed = null
            },
            onSave = { name, phone, occupation, bed, rent, deposit, joiningDate ->
                viewModel.addTenant(name, phone, occupation, bed, rent, deposit, joiningDate)
                showAddTenant = false
                preselectedBed = null
                showMessage("$name assigned to Room ${bed.roomNumber} Bed ${bed.bedLabel}")
            },
        )
    }

    if (showAddRoom) {
        AddRoomSheet(
            onDismiss = { showAddRoom = false },
            onSave = { floor, number, type, rentPerBed, bedCount ->
                viewModel.addRoom(floor, number, type, rentPerBed, bedCount)
                showAddRoom = false
                showMessage("Room $number added with $bedCount bed${if (bedCount > 1) "s" else ""}")
            },
        )
    }

    if (showAddComplaint) {
        AddComplaintSheet(
            roomNumbers = uiState.rooms.map { it.room.number }.ifEmpty { listOf("101") },
            onDismiss = { showAddComplaint = false },
            onSave = { title, category, roomNumber, tenantName, priority, description ->
                viewModel.addComplaint(title, category, roomNumber, tenantName, priority, description)
                showAddComplaint = false
                showMessage("Issue logged for Room $roomNumber")
            },
        )
    }

    val activeTenant = inspectedTenant?.let { t -> uiState.tenantsById[t.id] ?: t }
    if (activeTenant != null) {
        val currentBed = inspectedBed?.let { b ->
            uiState.rooms.flatMap { it.beds }.firstOrNull { it.id == b.id } ?: b
        }
        TenantDetailSheet(
            tenant = activeTenant,
            bed = currentBed,
            onDismiss = {
                inspectedTenant = null
                inspectedBed = null
            },
            onSetRentStatus = { status ->
                viewModel.setRentStatus(activeTenant.id, status)
                showMessage("${activeTenant.name} marked $status")
            },
            onToggleNotice = { bed ->
                viewModel.toggleBedNotice(bed)
                showMessage(if (bed.status == "notice") "Notice period cancelled" else "Marked on notice period")
            },
            onCall = { openDialer(activeTenant) },
            onWhatsApp = { openWhatsApp(activeTenant) },
            onVacate = {
                viewModel.vacateTenant(activeTenant)
                inspectedTenant = null
                inspectedBed = null
                showMessage("Bed vacated & ${activeTenant.name} checked out")
            },
        )
    }
}
