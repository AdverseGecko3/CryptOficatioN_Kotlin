package com.adversegecko3.cryptofication.ui.view

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.res.Resources
import com.adversegecko3.cryptofication.R
import com.adversegecko3.cryptofication.data.Preferences
import com.adversegecko3.cryptofication.utilities.Constants.CHANNEL_ID
import com.google.android.gms.ads.MobileAds
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class CryptOficatioNApp : Application() {

    @Inject
    lateinit var preferences: Preferences

    companion object {
        lateinit var mAppContext: Context
        lateinit var mResources: Resources
        lateinit var mPrefs: Preferences
    }

    override fun onCreate() {
        super.onCreate()

        // Get application context
        mAppContext = applicationContext

        // Get system resources
        mResources = resources

        // Set a Preferences instance
        mPrefs = preferences

        // Create notification channel
        createNotificationChannel()

        // Initialize AdMob
        MobileAds.initialize(this)
    }

    private fun createNotificationChannel() {
        val notificationChannel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.app_name),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        getSystemService(NotificationManager::class.java)?.createNotificationChannel(notificationChannel)
    }
}