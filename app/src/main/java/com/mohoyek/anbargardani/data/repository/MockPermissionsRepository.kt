package com.mohoyek.anbargardani.data.repository

import javax.inject.Inject
import javax.inject.Singleton

data class Company(val id: Int, val name: String)
data class Warehouse(val id: Int, val name: String)

/**
 * Mock permissions for Phase 2A. Replace with real SQL Server data in Phase 2B.
 */
@Singleton
class MockPermissionsRepository @Inject constructor() {

    val companies: List<Company> = listOf(
        Company(4, "شرکت راینو"),
        Company(5, "شرکت دوم")
    )

    fun years(companyId: Int): List<Int> = when (companyId) {
        4 -> listOf(1404, 1405)
        5 -> listOf(1404)
        else -> emptyList()
    }

    fun warehouses(companyId: Int, year: Int): List<Warehouse> = when (companyId) {
        4 -> listOf(
            Warehouse(1, "سيلو يک"),
            Warehouse(2, "سيلو دو"),
            Warehouse(3, "انبار سوم"),
            Warehouse(4, "انبار چهارم"),
            Warehouse(5, "انبار پنجم"),
            Warehouse(6, "انبار ششم"),
            Warehouse(7, "انبار هفتم"),
            Warehouse(8, "انبار هشتم"),
            Warehouse(9, "انبار نهم"),
            Warehouse(10, "دهخدا سيلو 2")
        )
        5 -> listOf(
            Warehouse(1, "سيلو يک"),
            Warehouse(2, "سيلو دو"),
            Warehouse(3, "انبار سوم")
        )
        else -> emptyList()
    }

    fun companyName(companyId: Int?): String? =
        companies.firstOrNull { it.id == companyId }?.name

    fun warehouseName(companyId: Int?, warehouseId: Int?): String? {
        if (companyId == null || warehouseId == null) return null
        return warehouses(companyId, 0).firstOrNull { it.id == warehouseId }?.name
    }
}
