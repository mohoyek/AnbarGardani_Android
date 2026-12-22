package com.mohoyek.anbargardani.di

import android.content.Context
import androidx.room.Room
import com.mohoyek.anbargardani.data.local.AppDatabase
import com.mohoyek.anbargardani.data.local.dao.CountDao
import com.mohoyek.anbargardani.data.local.dao.ProductDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "anbar_gardani.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideCountDao(database: AppDatabase): CountDao = database.countDao()

    @Provides
    @Singleton
    fun provideProductDao(database: AppDatabase): ProductDao = database.productDao()
}
