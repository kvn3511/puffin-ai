package com.example.puffinai.DI

import android.content.Context
import androidx.room.Room
import com.example.puffinai.data.local.PuffinDao
import com.example.puffinai.data.local.PuffinDatabase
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
    fun provideAppDatabase(@ApplicationContext context: Context): PuffinDatabase {
        return Room.databaseBuilder(context, PuffinDatabase::class.java, "puffin_ai_db")
            .build()
    }

    @Provides
    fun provideAutomationLogDao(db: PuffinDatabase): PuffinDao {
        return db.automationLogDao()
    }
}