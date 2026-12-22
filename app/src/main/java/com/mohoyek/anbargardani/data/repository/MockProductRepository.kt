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
            idKala = 31,
            codeSpeed = "1004",
            name = "کیس کامپیوتر یونیکو",
            vahedMain = "عدد",
            vahedSub = "کارتن",
            teadadVahed = 10.0,
            fiMiangin = 8_500_000.0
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
        ),
        Product(
            idKala = 104,
            codeSpeed = "3022",
            name = "ذرت دامی",
            vahedMain = "کیلوگرم",
            vahedSub = "کیسه",
            teadadVahed = 40.0,
            fiMiangin = 145_000.0
        ),
        Product(
            idKala = 105,
            codeSpeed = "3035",
            name = "یونجه خشک",
            vahedMain = "کیلوگرم",
            vahedSub = "کیسه",
            teadadVahed = 25.0,
            fiMiangin = 85_000.0
        ),
        Product(
            idKala = 106,
            codeSpeed = "3040",
            name = "سبوس گندم",
            vahedMain = "کیلوگرم",
            vahedSub = "کیسه",
            teadadVahed = 50.0,
            fiMiangin = 62_000.0
        ),
        Product(
            idKala = 107,
            codeSpeed = "3051",
            name = "کنجاله سویا",
            vahedMain = "کیلوگرم",
            vahedSub = "کیسه",
            teadadVahed = 50.0,
            fiMiangin = 210_000.0
        )
    )

    fun getProducts(): List<Product> = products
}
