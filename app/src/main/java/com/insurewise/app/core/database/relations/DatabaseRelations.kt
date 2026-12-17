package com.insurewise.app.core.database.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.insurewise.app.core.database.entities.ClaimAttachmentEntity
import com.insurewise.app.core.database.entities.ClaimRecordEntity
import com.insurewise.app.core.database.entities.InsurancePolicyEntity
import com.insurewise.app.core.database.entities.PolicyCoverageEntity

data class PolicyWithCoverage(
    @Embedded val policy: InsurancePolicyEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "policyId"
    )
    val coverages: List<PolicyCoverageEntity>
)

data class ClaimWithAttachments(
    @Embedded val claim: ClaimRecordEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "claimId"
    )
    val attachments: List<ClaimAttachmentEntity>
)
