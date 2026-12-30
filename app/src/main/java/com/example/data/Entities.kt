package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "rooms")
data class RoomEntity(
    @PrimaryKey val id: String,
    val floor: String,
    val number: String,
    val type: String,
    val rentPerBed: Int,
)

@Entity(
    tableName = "beds",
    foreignKeys = [
        ForeignKey(
            entity = RoomEntity::class,
            parentColumns = ["id"],
            childColumns = ["roomId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("roomId")],
)
data class BedEntity(
    @PrimaryKey val id: String,
    val roomId: String,
    val label: String,
    val status: String, // "occupied" | "vacant" | "notice"
    val tenantId: String? = null,
)

@Entity(tableName = "tenants")
data class TenantEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val roomId: String,
    val bedId: String,
    val roomNumber: String,
    val bedLabel: String,
    val joiningDate: String,
    val monthlyRent: Int,
    val securityDeposit: Int,
    val electricityBill: Int,
    val rentStatus: String, // "Paid" | "Pending" | "Overdue"
    val occupation: String,
)

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val roomNumber: String,
    val tenantName: String,
    val priority: String, // "High" | "Medium" | "Low"
    val status: String, // "Open" | "In Progress" | "Resolved"
    val date: String,
    val description: String,
)

data class RoomWithBeds(
    val room: RoomEntity,
    val beds: List<BedEntity>,
)

data class VacantBedOption(
    val roomId: String,
    val bedId: String,
    val roomNumber: String,
    val bedLabel: String,
    val floor: String,
    val roomType: String,
    val rentPerBed: Int,
)
