package com.grameenlight.app.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.grameenlight.app.data.remote.FirebaseService
import com.grameenlight.app.data.repository.ComplaintRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideFirebaseService(): FirebaseService = FirebaseService()

    @Provides
    @Singleton
    fun provideComplaintRepository(firebaseService: FirebaseService): ComplaintRepository = 
        ComplaintRepository(firebaseService)
}
