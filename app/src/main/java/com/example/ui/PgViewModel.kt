package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BedEntity
import com.example.data.ComplaintEntity
import com.example.data.PgRepository
import com.example.data.RoomEntity
import com.example.data.RoomWithBeds
import com.example.data.TenantEntity
import com.example.data.VacantBedOption
import com.example.util.CurrencyUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PgTab(val route: String) {
    DASHBOARD("dashboard"),
    ROOMS("rooms"),
    TENANTS("tenants"),
    BILLING("billing"),
    COMPLAINTS("complaints"),
}

data class PgStats(
    val totalBeds: Int = 0,
    val occupiedBeds: Int = 0,
    val vacantBeds: Int = 0,
    val noticeBeds: Int = 0,
    val monthlyCollected: Int = 0,
    val pendingDues: Int = 0,
    val overdueDues: Int = 0,
    val totalElectricity: Int = 0,
    val totalExpected: Int = 0,
    val openComplaints: Int = 0,
    val occupancyRate: Int = 0,
    val collectionRate: Int = 0,
)

data class PgUiState(
    val isLoading: Boolean = true,
    val rooms: List<RoomWithBeds> = emptyList(),
    val floors: List<Pair<String, List<RoomWithBeds>>> = emptyList(),
    val tenants: List<TenantEntity> = emptyList(),
    val tenantsById: Map<String, TenantEntity> = emptyMap(),
    val complaints: List<ComplaintEntity> = emptyList(),
    val vacantBedOptions: List<VacantBedOption> = emptyList(),
    val stats: PgStats = PgStats(),
)

private data class RawPgData(
    val rooms: List<RoomEntity>,
    val beds: List<BedEntity>,
    val tenants: List<TenantEntity>,
    val complaints: List<ComplaintEntity>,
)

class PgViewModel(private val repository: PgRepository) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
            _isLoading.value = false
        }
    }

    val uiState: StateFlow<PgUiState> = combine(
        repository.rooms,
        repository.beds,
        repository.tenants,
        repository.complaints,
        _isLoading,
    ) { rooms, beds, tenants, complaints, isLoading ->
        buildUiState(
            data = RawPgData(rooms, beds, tenants, complaints),
            isLoading = isLoading,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PgUiState(isLoading = true),
    )

    private fun buildUiState(data: RawPgData, isLoading: Boolean): PgUiState {
        val bedsByRoom = data.beds.groupBy { it.roomId }
        val roomsWithBeds = data.rooms.map { room ->
            RoomWithBeds(
                room = room,
                beds = bedsByRoom[room.id].orEmpty().sortedBy { it.label },
            )
        }
        val floors = roomsWithBeds
            .groupBy { it.room.floor }
            .entries
            .sortedBy { it.key }
            .map { it.key to it.value.sortedBy { r -> r.room.number } }

        val vacantOptions = roomsWithBeds.flatMap { rwb ->
            rwb.beds
                .filter { it.status == "vacant" }
                .map { bed ->
                    VacantBedOption(
                        roomId = rwb.room.id,
                        bedId = bed.id,
                        roomNumber = rwb.room.number,
                        bedLabel = bed.label,
                        floor = rwb.room.floor,
                        roomType = rwb.room.type,
                        rentPerBed = rwb.room.rentPerBed,
                    )
                }
        }

        val totalBeds = data.beds.size
        val occupiedBeds = data.beds.count { it.status == "occupied" }
        val vacantBeds = data.beds.count { it.status == "vacant" }
        val noticeBeds = data.beds.count { it.status == "notice" }

        val monthlyCollected = data.tenants
            .filter { it.rentStatus == "Paid" }
            .sumOf { it.monthlyRent + it.electricityBill }
        val pendingDues = data.tenants
            .filter { it.rentStatus == "Pending" }
            .sumOf { it.monthlyRent + it.electricityBill }
        val overdueDues = data.tenants
            .filter { it.rentStatus == "Overdue" }
            .sumOf { it.monthlyRent + it.electricityBill }
        val totalElectricity = data.tenants.sumOf { it.electricityBill }
        val totalExpected = monthlyCollected + pendingDues + overdueDues

        val occupancyRate = if (totalBeds > 0) {
            (((occupiedBeds + noticeBeds).toFloat() / totalBeds) * 100f).toInt()
        } else {
            0
        }
        val collectionRate = if (totalExpected > 0) {
            ((monthlyCollected.toFloat() / totalExpected) * 100f).toInt()
        } else {
            0
        }
        val openComplaints = data.complaints.count { it.status != "Resolved" }

        return PgUiState(
            isLoading = isLoading,
            rooms = roomsWithBeds,
            floors = floors,
            tenants = data.tenants,
            tenantsById = data.tenants.associateBy { it.id },
            complaints = data.complaints,
            vacantBedOptions = vacantOptions,
            stats = PgStats(
                totalBeds = totalBeds,
                occupiedBeds = occupiedBeds,
                vacantBeds = vacantBeds,
                noticeBeds = noticeBeds,
                monthlyCollected = monthlyCollected,
                pendingDues = pendingDues + overdueDues,
                overdueDues = overdueDues,
                totalElectricity = totalElectricity,
                totalExpected = totalExpected,
                openComplaints = openComplaints,
                occupancyRate = occupancyRate,
                collectionRate = collectionRate,
            ),
        )
    }

    fun addTenant(
        name: String,
        phone: String,
        occupation: String,
        bedOption: VacantBedOption,
        monthlyRent: Int,
        securityDeposit: Int,
        joiningDate: String,
    ) {
        viewModelScope.launch {
            repository.addTenant(
                name = name,
                phone = phone,
                occupation = occupation,
                bedOption = bedOption,
                monthlyRent = monthlyRent,
                securityDeposit = securityDeposit,
                joiningDate = joiningDate,
            )
        }
    }

    fun addRoom(
        floor: String,
        number: String,
        type: String,
        rentPerBed: Int,
        bedCount: Int,
    ) {
        viewModelScope.launch {
            repository.addRoomWithBeds(
                floor = floor,
                number = number,
                type = type,
                rentPerBed = rentPerBed,
                bedCount = bedCount,
            )
        }
    }

    fun toggleBedNotice(bed: BedEntity) {
        if (bed.tenantId == null) return
        val nextStatus = if (bed.status == "notice") "occupied" else "notice"
        viewModelScope.launch {
            repository.updateBedStatus(bed.id, nextStatus, bed.tenantId)
        }
    }

    fun vacateTenant(tenant: TenantEntity) {
        viewModelScope.launch {
            repository.vacateTenant(tenant)
        }
    }

    fun toggleRentStatus(tenant: TenantEntity) {
        viewModelScope.launch {
            repository.toggleRentStatus(tenant)
        }
    }

    fun setRentStatus(tenantId: String, status: String) {
        viewModelScope.launch {
            repository.setRentStatus(tenantId, status)
        }
    }

    fun updateElectricityBill(tenantId: String, amount: Int) {
        viewModelScope.launch {
            repository.updateElectricityBill(tenantId, amount)
        }
    }

    fun addComplaint(
        title: String,
        category: String,
        roomNumber: String,
        tenantName: String,
        priority: String,
        description: String,
    ) {
        viewModelScope.launch {
            repository.addComplaint(
                title = title,
                category = category,
                roomNumber = roomNumber,
                tenantName = tenantName,
                priority = priority,
                description = description,
                date = CurrencyUtils.todayIsoDate(),
            )
        }
    }

    fun cycleComplaintStatus(complaint: ComplaintEntity) {
        viewModelScope.launch {
            repository.cycleComplaintStatus(complaint)
        }
    }

    fun deleteComplaint(complaintId: String) {
        viewModelScope.launch {
            repository.deleteComplaint(complaintId)
        }
    }

    class Factory(private val repository: PgRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PgViewModel::class.java)) {
                return PgViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
