package com.insurewise.app.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.insurewise.app.core.database.dao.CalculatorDao
import com.insurewise.app.core.database.dao.ClaimDao
import com.insurewise.app.core.database.dao.CountryProfileDao
import com.insurewise.app.core.database.dao.DocumentDao
import com.insurewise.app.core.database.dao.LearningDao
import com.insurewise.app.core.database.dao.PolicyDao
import com.insurewise.app.core.database.dao.ReminderDao
import com.insurewise.app.core.database.dao.UserPreferenceDao
import com.insurewise.app.core.database.entities.BookmarkEntity
import com.insurewise.app.core.database.entities.ChapterProgressEntity
import com.insurewise.app.core.database.entities.ClaimAttachmentEntity
import com.insurewise.app.core.database.entities.ClaimRecordEntity
import com.insurewise.app.core.database.entities.CountryProfileEntity
import com.insurewise.app.core.database.entities.DeductibleCalculationEntity
import com.insurewise.app.core.database.entities.GlossaryBookmarkEntity
import com.insurewise.app.core.database.entities.InsuranceBudgetEntity
import com.insurewise.app.core.database.entities.InsuranceDocumentEntity
import com.insurewise.app.core.database.entities.InsurancePolicyEntity
import com.insurewise.app.core.database.entities.PolicyComparisonEntity
import com.insurewise.app.core.database.entities.PolicyCoverageEntity
import com.insurewise.app.core.database.entities.PremiumCalculationEntity
import com.insurewise.app.core.database.entities.ReminderEntity
import com.insurewise.app.core.database.entities.UserPreferenceEntity

@Database(
    entities = [
        UserPreferenceEntity::class,
        CountryProfileEntity::class,
        InsurancePolicyEntity::class,
        PolicyCoverageEntity::class,
        PolicyComparisonEntity::class,
        PremiumCalculationEntity::class,
        DeductibleCalculationEntity::class,
        InsuranceBudgetEntity::class,
        ClaimRecordEntity::class,
        ClaimAttachmentEntity::class,
        InsuranceDocumentEntity::class,
        ReminderEntity::class,
        ChapterProgressEntity::class,
        BookmarkEntity::class,
        GlossaryBookmarkEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class InsureWiseDatabase : RoomDatabase() {
    abstract fun userPreferenceDao(): UserPreferenceDao
    abstract fun countryProfileDao(): CountryProfileDao
    abstract fun policyDao(): PolicyDao
    abstract fun calculatorDao(): CalculatorDao
    abstract fun claimDao(): ClaimDao
    abstract fun documentDao(): DocumentDao
    abstract fun reminderDao(): ReminderDao
    abstract fun learningDao(): LearningDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE insurance_policies ADD COLUMN isArchived INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_insurance_policies_insurerName ON insurance_policies(insurerName)"
                )
            }
        }
    }
}
