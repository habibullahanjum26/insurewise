package com.insurewise.app

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.insurewise.app.core.database.InsureWiseDatabase
import com.insurewise.app.core.database.entities.ClaimAttachmentEntity
import com.insurewise.app.core.database.entities.ClaimRecordEntity
import com.insurewise.app.core.database.entities.InsurancePolicyEntity
import com.insurewise.app.core.database.entities.PolicyCoverageEntity
import com.insurewise.app.core.database.entities.ReminderEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class InsureWiseDatabaseTest {

    private lateinit var db: InsureWiseDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, InsureWiseDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `save policy with coverages transaction and cascade delete`() = runTest {
        val policyId = db.policyDao().savePolicyWithCoverages(
            policy = InsurancePolicyEntity(
                insurerName = "Test Insurer",
                policyName = "Silver",
                premiumAmount = 1200.0,
                isAnnualPremium = true,
                deductibleAmount = 500.0,
                durationMonths = 12,
                currencySymbol = "$",
                exclusionsText = "Track use",
                notes = "Note"
            ),
            coverages = listOf(
                PolicyCoverageEntity(policyId = 0L, coverageKey = "LIABILITY", displayLabel = "Liability", isIncluded = true, limitAmount = 100000.0),
                PolicyCoverageEntity(policyId = 0L, coverageKey = "GLASS", displayLabel = "Glass", isIncluded = false, limitAmount = null)
            )
        )

        val loaded = db.policyDao().getPolicyWithCoverage(policyId)
        assertEquals("Test Insurer", loaded?.policy?.insurerName)
        assertEquals(2, loaded?.coverages?.size)

        db.policyDao().deletePolicyById(policyId)
        assertNull(db.policyDao().getPolicyWithCoverage(policyId))
    }

    @Test
    fun `save claim with attachments transaction`() = runTest {
        val claimId = db.claimDao().saveClaimWithAttachments(
            claim = ClaimRecordEntity(
                title = "Bumper Scrape",
                locationText = "Main & 5th",
                everyoneSafe = true
            ),
            attachments = listOf(
                ClaimAttachmentEntity(claimId = 0L, uriString = "content://photo/1", displayName = "Front", mimeType = "image/jpeg")
            )
        )

        val rel = db.claimDao().getClaimWithAttachments(claimId)
        assertEquals("Bumper Scrape", rel?.claim?.title)
        assertEquals(1, rel?.attachments?.size)
    }

    @Test
    fun `reminders query returns active reminders sorted`() = runTest {
        db.reminderDao().insertReminder(
            ReminderEntity(
                reminderType = "RENEWAL",
                title = "Policy Renewal",
                notes = "Compare quotes",
                triggerAtMillis = 2000L,
                status = "ACTIVE"
            )
        )
        db.reminderDao().insertReminder(
            ReminderEntity(
                reminderType = "CUSTOM",
                title = "Completed Task",
                notes = "",
                triggerAtMillis = 1000L,
                status = "COMPLETED"
            )
        )

        val all = db.reminderDao().observeReminders().first()
        assertEquals(2, all.size)
        assertEquals("Policy Renewal", all.first().title)
        assertEquals(1, db.reminderDao().getActiveReminders().size)
    }
}
