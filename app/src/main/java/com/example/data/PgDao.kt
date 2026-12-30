package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PgDao {
    @Query("SELECT * FROM rooms ORDER BY floor ASC, number ASC")
    fun observeRooms(): Flow<List<RoomEntity>>

    @Query("SELECT * FROM beds ORDER BY roomId ASC, label ASC")
    fun observeBeds(): Flow<List<BedEntity>>

    @Query("SELECT * FROM tenants ORDER BY roomNumber ASC, bedLabel ASC")
    fun observeTenants(): Flow<List<TenantEntity>>

    @Query("SELECT * FROM complaints ORDER BY date DESC, id DESC")
    fun observeComplaints(): Flow<List<ComplaintEntity>>

    @Query("SELECT COUNT(*) FROM rooms")
    suspend fun countRooms(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRooms(rooms: List<RoomEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoom(room: RoomEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBeds(beds: List<BedEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTenants(tenants: List<TenantEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTenant(tenant: TenantEntity)

    @Update
    suspend fun updateTenant(tenant: TenantEntity)

    @Query("DELETE FROM tenants WHERE id = :tenantId")
    suspend fun deleteTenantById(tenantId: String)

    @Query("UPDATE beds SET status = :status, tenantId = :tenantId WHERE id = :bedId")
    suspend fun updateBedStatus(bedId: String, status: String, tenantId: String?)

    @Query("UPDATE tenants SET electricityBill = :amount WHERE id = :tenantId")
    suspend fun updateElectricityBill(tenantId: String, amount: Int)

    @Query("UPDATE tenants SET rentStatus = :status WHERE id = :tenantId")
    suspend fun updateRentStatus(tenantId: String, status: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaints(complaints: List<ComplaintEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComplaint(complaint: ComplaintEntity)

    @Update
    suspend fun updateComplaint(complaint: ComplaintEntity)

    @Query("DELETE FROM complaints WHERE id = :complaintId")
    suspend fun deleteComplaintById(complaintId: String)

    @Transaction
    suspend fun addRoomWithBeds(room: RoomEntity, beds: List<BedEntity>) {
        insertRoom(room)
        insertBeds(beds)
    }

    @Transaction
    suspend fun onboardTenant(tenant: TenantEntity) {
        insertTenant(tenant)
        updateBedStatus(bedId = tenant.bedId, status = "occupied", tenantId = tenant.id)
    }

    @Transaction
    suspend fun vacateTenant(tenant: TenantEntity) {
        deleteTenantById(tenant.id)
        updateBedStatus(bedId = tenant.bedId, status = "vacant", tenantId = null)
    }
}
