package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PgRepository(private val dao: PgDao) {
    val rooms: Flow<List<RoomEntity>> = dao.observeRooms()
    val beds: Flow<List<BedEntity>> = dao.observeBeds()
    val tenants: Flow<List<TenantEntity>> = dao.observeTenants()
    val complaints: Flow<List<ComplaintEntity>> = dao.observeComplaints()

    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.countRooms() == 0) {
            dao.insertRooms(InitialSeedData.rooms)
            dao.insertBeds(InitialSeedData.beds)
            dao.insertTenants(InitialSeedData.tenants)
            dao.insertComplaints(InitialSeedData.complaints)
        }
    }

    suspend fun addRoomWithBeds(
        floor: String,
        number: String,
        type: String,
        rentPerBed: Int,
        bedCount: Int,
    ) {
        val now = System.currentTimeMillis()
        val roomId = "r-$now"
        val cleanNumber = number.trim()
        val labels = listOf("A", "B", "C", "D")
        val clampedCount = bedCount.coerceIn(1, 4)
        val room = RoomEntity(
            id = roomId,
            floor = floor,
            number = cleanNumber,
            type = type,
            rentPerBed = rentPerBed.coerceAtLeast(1000),
        )
        val beds = (0 until clampedCount).map { idx ->
            BedEntity(
                id = "b-$cleanNumber-${labels[idx].lowercase()}-$now",
                roomId = roomId,
                label = labels[idx],
                status = "vacant",
                tenantId = null,
            )
        }
        dao.addRoomWithBeds(room, beds)
    }

    suspend fun addTenant(
        name: String,
        phone: String,
        occupation: String,
        bedOption: VacantBedOption,
        monthlyRent: Int,
        securityDeposit: Int,
        joiningDate: String,
    ) {
        val tenantId = "t-${System.currentTimeMillis()}"
        val cleanPhone = phone.filter { it.isDigit() }.takeLast(10)
        val tenant = TenantEntity(
            id = tenantId,
            name = name.trim(),
            phone = cleanPhone,
            roomId = bedOption.roomId,
            bedId = bedOption.bedId,
            roomNumber = bedOption.roomNumber,
            bedLabel = bedOption.bedLabel,
            joiningDate = joiningDate,
            monthlyRent = monthlyRent,
            securityDeposit = securityDeposit,
            electricityBill = 0,
            rentStatus = "Pending",
            occupation = occupation.trim().ifEmpty { "Working Professional" },
        )
        dao.onboardTenant(tenant)
    }

    suspend fun updateBedStatus(bedId: String, status: String, tenantId: String?) {
        dao.updateBedStatus(bedId, status, tenantId)
    }

    suspend fun vacateTenant(tenant: TenantEntity) {
        dao.vacateTenant(tenant)
    }

    suspend fun setRentStatus(tenantId: String, status: String) {
        dao.updateRentStatus(tenantId, status)
    }

    suspend fun toggleRentStatus(tenant: TenantEntity) {
        val next = if (tenant.rentStatus == "Paid") "Pending" else "Paid"
        dao.updateRentStatus(tenant.id, next)
    }

    suspend fun updateElectricityBill(tenantId: String, amount: Int) {
        dao.updateElectricityBill(tenantId, amount.coerceAtLeast(0))
    }

    suspend fun addComplaint(
        title: String,
        category: String,
        roomNumber: String,
        tenantName: String,
        priority: String,
        description: String,
        date: String,
    ) {
        val ticket = ComplaintEntity(
            id = "c-${System.currentTimeMillis()}",
            title = title.trim(),
            category = category,
            roomNumber = roomNumber,
            tenantName = tenantName.trim().ifEmpty { "Resident" },
            priority = priority,
            status = "Open",
            date = date,
            description = description.trim(),
        )
        dao.insertComplaint(ticket)
    }

    suspend fun cycleComplaintStatus(complaint: ComplaintEntity) {
        val order = listOf("Open", "In Progress", "Resolved")
        val nextIdx = (order.indexOf(complaint.status) + 1) % order.size
        dao.updateComplaint(complaint.copy(status = order[nextIdx]))
    }

    suspend fun deleteComplaint(complaintId: String) {
        dao.deleteComplaintById(complaintId)
    }
}
