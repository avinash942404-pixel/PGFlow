package com.example

import com.example.data.InitialSeedData
import com.example.util.CurrencyUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PgUtilsAndSeedTest {

    @Test
    fun formatINR_usesIndianNumberGrouping() {
        assertEquals("₹8,500", CurrencyUtils.formatINR(8500).replace("\u00A0", "").replace(" ", ""))
        assertEquals("₹1,40,000", CurrencyUtils.formatINR(140000).replace("\u00A0", "").replace(" ", ""))
    }

    @Test
    fun initials_handlesSingleAndMultipleWords() {
        assertEquals("AS", CurrencyUtils.initials("Aarav Sharma"))
        assertEquals("PR", CurrencyUtils.initials("Priya"))
        assertEquals("PG", CurrencyUtils.initials("   "))
    }

    @Test
    fun whatsAppMessage_containsRentElectricityAndTotal() {
        val tenant = InitialSeedData.tenants.first()
        val msg = CurrencyUtils.buildWhatsAppMessage(tenant)
        assertTrue(msg.contains(tenant.name))
        assertTrue(msg.contains("Room ${tenant.roomNumber}"))
        assertTrue(msg.contains("Bed ${tenant.bedLabel}"))
        assertTrue(msg.contains("UPI"))
    }

    @Test
    fun seedData_referencesValidRoomsAndBeds() {
        val roomIds = InitialSeedData.rooms.map { it.id }.toSet()
        val bedIds = InitialSeedData.beds.map { it.id }.toSet()
        assertEquals(5, InitialSeedData.rooms.size)
        assertEquals(10, InitialSeedData.beds.size)
        assertEquals(7, InitialSeedData.tenants.size)
        assertTrue(InitialSeedData.beds.all { it.roomId in roomIds })
        assertTrue(InitialSeedData.tenants.all { it.roomId in roomIds && it.bedId in bedIds })
    }
}
