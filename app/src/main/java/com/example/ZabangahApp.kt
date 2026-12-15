package com.example

import android.app.Application
import com.example.audio.AudioSpeechManager
import com.example.data.curriculum.CurriculumRepository
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.ZabangahDatabase
import com.example.data.repository.ZabangahRepository
import com.example.domain.ConfigurableIranStoreBillingGateway
import com.example.domain.ConfigurableRewardedAdGateway
import com.example.domain.RewardedAdGateway
import com.example.domain.StoreBillingGateway

class AppContainer(application: Application) {
    val database: ZabangahDatabase = ZabangahDatabase.getInstance(application)
    val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository(application)
    val curriculumRepository: CurriculumRepository = CurriculumRepository(application)
    val zabangahRepository: ZabangahRepository = ZabangahRepository(
        dao = database.zabangahDao(),
        preferences = preferencesRepository,
        curriculum = curriculumRepository
    )
    val audioSpeechManager: AudioSpeechManager = AudioSpeechManager(application)
    val billingGateway: StoreBillingGateway = ConfigurableIranStoreBillingGateway()
    val rewardedAdGateway: RewardedAdGateway = ConfigurableRewardedAdGateway()
}

class ZabangahApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTerminate() {
        super.onTerminate()
        container.audioSpeechManager.release()
    }
}
