package com.adversegecko3.cryptofication.data.notification

import android.Manifest
import android.app.Notification
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.adversegecko3.cryptofication.R
import com.adversegecko3.cryptofication.data.Preferences
import com.adversegecko3.cryptofication.data.model.Crypto
import com.adversegecko3.cryptofication.domain.GetCryptoAlertsOnlineUseCase
import com.adversegecko3.cryptofication.ui.view.MainActivity
import com.adversegecko3.cryptofication.utilities.Constants.CHANNEL_ID
import com.adversegecko3.cryptofication.utilities.customFormattedPercentage
import com.adversegecko3.cryptofication.utilities.customFormattedPrice
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException
import javax.inject.Inject

@AndroidEntryPoint
class NotificationReceiver : BroadcastReceiver() {

    @Inject
    lateinit var getCryptoOnlineUseCase: GetCryptoAlertsOnlineUseCase

    @Inject
    lateinit var preferences: Preferences

    private val groupKey = "com.kotlin.CryptOficatioN"

    override fun onReceive(context: Context?, intent: Intent?) {
        if (preferences.getAlertEnabled()) {
            CoroutineScope(Dispatchers.Main).launch {
                val cryptoAlerts = loadData()
                showNotification(cryptoAlerts, context)
            }
        }
    }

    private fun showNotification(cryptoList: List<Crypto>, context: Context?) {
        val listNotifications = arrayListOf<Notification>()
        val i = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        for ((index, crypto: Crypto) in cryptoList.withIndex()) {
            val cryptoSymbol = crypto.symbol.uppercase()
            val cryptoPrice = crypto.current_price.customFormattedPrice(preferences.getCurrencySymbol())
            val cryptoPriceChange =
                crypto.price_change_24h.customFormattedPrice(preferences.getCurrencySymbol())
            val cryptoPercentageChange =
                crypto.price_change_percentage_24h.customFormattedPercentage()
            var title: String
            var body: String
            var shortBody: String
            if (crypto.price_change_percentage_24h >= 0) {
                title = "\uD83D\uDCC8 $cryptoSymbol \uD83D\uDCC8"
                body = context!!.getString(
                    R.string.NOTIFICATIONS_BODY_POSITIVE,
                    crypto.name,
                    cryptoPercentageChange,
                    cryptoPriceChange,
                    cryptoPrice
                )
                shortBody = context.getString(
                    R.string.NOTIFICATIONS_SHORT_BODY_POSITIVE,
                    crypto.name,
                    cryptoPercentageChange
                )
            } else {
                title = "\uD83D\uDCC9 $cryptoSymbol \uD83D\uDCC9"
                body = context!!.getString(
                    R.string.NOTIFICATIONS_BODY_NEGATIVE,
                    crypto.name,
                    cryptoPercentageChange,
                    cryptoPriceChange,
                    cryptoPrice
                )
                shortBody = context.getString(
                    R.string.NOTIFICATIONS_SHORT_BODY_NEGATIVE,
                    crypto.name,
                    cryptoPercentageChange
                )
            }

            i.putExtra("lastActivity", "alerts${crypto.id}")
            val pi =
                PendingIntent.getActivity(
                    context,
                    index + 1,
                    i,
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else PendingIntent.FLAG_UPDATE_CURRENT
                )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID).apply {
                setSmallIcon(R.drawable.cryptofication_logo_short_white)
                setContentTitle(title)
                setStyle(NotificationCompat.BigTextStyle().bigText(body))
                setContentText(shortBody)
                priority = NotificationCompat.PRIORITY_DEFAULT
                setAutoCancel(true)
                setGroup(groupKey)
                setContentIntent(pi)
            }.build()

            listNotifications.add(notification)
        }

        val notificationSummary = NotificationCompat.Builder(context!!, CHANNEL_ID).apply {
            setSmallIcon(R.drawable.cryptofication_logo_short_white)
            setContentTitle("Summary")
            setContentText("${listNotifications.size} new notifications")
            setGroup(groupKey)
            setGroupSummary(true)
        }.build()

        with(NotificationManagerCompat.from(context)) {
            for ((index, notification: Notification) in listNotifications.withIndex()) {
                if (ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    return
                }
                notify(200 + (index + 1), notification)
            }
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            notify(200, notificationSummary)
        }
    }

    private suspend fun loadData(): List<Crypto> {
        var result: List<Crypto> = emptyList()
        do {
            try {
                // Get Cryptos from the API (online)
                result = getCryptoOnlineUseCase()
            } catch (e: SocketTimeoutException) {
                e.printStackTrace()
            }
        } while (result.isEmpty())
        return result
    }
}