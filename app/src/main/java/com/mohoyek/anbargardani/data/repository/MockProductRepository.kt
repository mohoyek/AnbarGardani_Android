package com.mohoyek.anbargardani.data.repository

import com.mohoyek.anbargardani.domain.model.Product
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockProductRepository @Inject constructor() {

    private val products = listOf(
        Product(
            idKala = 29,
            codeSpeed = "1002",
            name = "Monitor univo um22800",
            vahedMain = "عدد",
            vahedSub = "کارتن",
            teadadVahed = 50.0,
            fiMiangin = 12_500_000.0
        ),
        Product(
            idKala = 30,
            codeSpeed = "1003",
            name = "Monitor univo um24700",
            vahedMain = "عدد",
            vahedSub = "کارتن",
            teadadVahed = 30.0,
            fiMiangin = 15_800_000.0
        ),
        Product(
            idKala = 101,
            codeSpeed = "2031",
            name = "برنج طارم ۱۰ کیلویی",
            vahedMain = "کیسه",
            vahedSub = "کارتن",
            teadadVahed = 4.0,
            fiMiangin = 1_150_000.0
        ),
        Product(
            idKala = 102,
            codeSpeed = "2044",
            name = "روغن آفتابگردان ۱.۸ لیتری",
            vahedMain = "عدد",
            vahedSub = "کارتن",
            teadadVahed = 6.0,
            fiMiangin = 780_000.0
        ),
        Product(
            idKala = 103,
            codeSpeed = "3010",
            name = "کیسه پلاستیکی بزرگ",
            vahedMain = "بسته",
            vahedSub = "عدد",
            teadadVahed = 30.0,
            fiMiangin = 95_000.0
        )
    )

    fun getProducts(): List<Product> = products

    fun findById(idKala: Int): Product? = products.firstOrNull { it.idKala == idKala }
}
