package com.insurewise.app.core.di

import android.content.Context
import androidx.room.Room
import com.insurewise.app.core.database.InsureWiseDatabase
import com.insurewise.app.core.database.dao.CalculatorDao
import com.insurewise.app.core.database.dao.ClaimDao
import com.insurewise.app.core.database.dao.CountryProfileDao
import com.insurewise.app.core.database.dao.DocumentDao
import com.insurewise.app.core.database.dao.LearningDao
import com.insurewise.app.core.database.dao.PolicyDao
import com.insurewise.app.core.database.dao.ReminderDao
import com.insurewise.app.core.database.dao.UserPreferenceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideInsureWiseDatabase(@ApplicationContext context: Context): InsureWiseDatabase =
        Room.databaseBuilder(
            context,
            InsureWiseDatabase::class.java,
            "insurewise_offline.db"
        )
            .addMigrations(InsureWiseDatabase.MIGRATION_1_2)
            .build()

    @Provides fun provideUserPreferenceDao(db: InsureWiseDatabase): UserPreferenceDao = db.userPreferenceDao()
    @Provides fun provideCountryProfileDao(db: InsureWiseDatabase): CountryProfileDao = db.countryProfileDao()
    @Provides fun providePolicyDao(db: InsureWiseDatabase): PolicyDao = db.policyDao()
    @Provides fun provideCalculatorDao(db: InsureWiseDatabase): CalculatorDao = db.calculatorDao()
    @Provides fun provideClaimDao(db: InsureWiseDatabase): ClaimDao = db.claimDao()
    @Provides fun provideDocumentDao(db: InsureWiseDatabase): DocumentDao = db.documentDao()
    @Provides fun provideReminderDao(db: InsureWiseDatabase): ReminderDao = db.reminderDao()
    @Provides fun provideLearningDao(db: InsureWiseDatabase): LearningDao = db.learningDao()
}
