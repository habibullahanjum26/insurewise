package com.insurewise.app.core.di

import com.insurewise.app.data.repository.CalculatorRepositoryImpl
import com.insurewise.app.data.repository.ClaimRepositoryImpl
import com.insurewise.app.data.repository.DocumentRepositoryImpl
import com.insurewise.app.data.repository.LearningRepositoryImpl
import com.insurewise.app.data.repository.PolicyRepositoryImpl
import com.insurewise.app.data.repository.ReminderRepositoryImpl
import com.insurewise.app.data.repository.UserProfileRepositoryImpl
import com.insurewise.app.domain.repository.CalculatorRepository
import com.insurewise.app.domain.repository.ClaimRepository
import com.insurewise.app.domain.repository.DocumentRepository
import com.insurewise.app.domain.repository.LearningRepository
import com.insurewise.app.domain.repository.PolicyRepository
import com.insurewise.app.domain.repository.ReminderRepository
import com.insurewise.app.domain.repository.UserProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindUserProfileRepository(impl: UserProfileRepositoryImpl): UserProfileRepository

    @Binds @Singleton
    abstract fun bindPolicyRepository(impl: PolicyRepositoryImpl): PolicyRepository

    @Binds @Singleton
    abstract fun bindCalculatorRepository(impl: CalculatorRepositoryImpl): CalculatorRepository

    @Binds @Singleton
    abstract fun bindClaimRepository(impl: ClaimRepositoryImpl): ClaimRepository

    @Binds @Singleton
    abstract fun bindDocumentRepository(impl: DocumentRepositoryImpl): DocumentRepository

    @Binds @Singleton
    abstract fun bindReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository

    @Binds @Singleton
    abstract fun bindLearningRepository(impl: LearningRepositoryImpl): LearningRepository
}
