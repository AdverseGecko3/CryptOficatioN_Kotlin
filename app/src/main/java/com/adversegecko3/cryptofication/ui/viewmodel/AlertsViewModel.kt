package com.adversegecko3.cryptofication.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adversegecko3.cryptofication.R
import com.adversegecko3.cryptofication.data.model.Crypto
import com.adversegecko3.cryptofication.data.model.CryptoAlert
import com.adversegecko3.cryptofication.data.repos.CryptoAlertRepository
import com.adversegecko3.cryptofication.domain.GetCryptoAlertsBitcoinUseCase
import com.adversegecko3.cryptofication.domain.GetCryptoAlertsOfflineUseCase
import com.adversegecko3.cryptofication.domain.GetCryptoAlertsOnlineUseCase
import com.adversegecko3.cryptofication.utilities.Constants
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.SocketTimeoutException
import javax.inject.Inject

@HiltViewModel
class AlertsViewModel @Inject constructor(
    private val getCryptoOnlineUseCase: GetCryptoAlertsOnlineUseCase,
    private val getBitcoinUseCase: GetCryptoAlertsBitcoinUseCase,
    private val getCryptoOfflineUseCase: GetCryptoAlertsOfflineUseCase,
    private val mRoom: CryptoAlertRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {
    val cryptoLiveData = MutableLiveData<List<Any>>()
    data class Portfolio(val alerts: List<CryptoAlert>, val bitcoinPrice: Double?)

    val portfolioLiveData = MutableLiveData<Portfolio>()
    val isLoading = MutableLiveData<Boolean>()
    val error = MutableLiveData<String>()

    var alreadyLaunched = false
    var orderOption = 0
    var orderFilter = 0
    var lastSelectedFilterItem = 0
    var isSearchOpen = false
    var query = ""

    var cryptoList: ArrayList<Any> = arrayListOf()

    fun onCreate() {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val savedAlerts = mRoom.getAllAlerts()
                if (savedAlerts.isEmpty()) {
                    cryptoLiveData.value = emptyList()
                    publishPortfolio(emptyList(), emptyList())
                    return@launch
                }

                val quotes = getCryptoOnlineUseCase()
                if (quotes.isEmpty()) {
                    error.value = "Error while getting cryptos Online!"
                    return@launch
                }

                val updatedAlerts = mRoom.refreshPrices(savedAlerts, quotes)
                val savedIds = updatedAlerts.mapTo(hashSetOf()) { it.id }
                val sortedQuotes = sortCryptoList(quotes.filter { it.id in savedIds })
                cryptoLiveData.value = sortedQuotes
                publishPortfolio(updatedAlerts, sortedQuotes)
            } catch (e: SocketTimeoutException) {
                Log.w("AlertsViewModel", "Alert refresh timed out", e)
                error.value = "Error while getting cryptos Online!"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun onAlertsUpdated() {
        viewModelScope.launch {
            val alerts = mRoom.getAllAlerts()
            publishPortfolio(alerts, sortCryptoList(getCryptoOfflineUseCase()))
        }
    }

    fun onFilterChanged() {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val alerts = mRoom.getAllAlerts()
                if (alerts.isEmpty()) return@launch

                val savedIds = alerts.mapTo(hashSetOf()) { it.id }
                val quotes = sortCryptoList(getCryptoOfflineUseCase().filter { it.id in savedIds })
                if (quotes.isEmpty()) {
                    error.value = "Error while getting cryptos Offline!"
                } else {
                    cryptoLiveData.value = quotes
                }
                publishPortfolio(alerts, quotes)
            } finally {
                isLoading.value = false
            }
        }
    }

    private fun publishPortfolio(alerts: List<CryptoAlert>, sortedQuotes: List<Crypto>) {
        val remaining = alerts.associateByTo(linkedMapOf()) { it.id }
        val ordered = sortedQuotes.mapNotNull { remaining.remove(it.id) } + remaining.values
        portfolioLiveData.value = Portfolio(ordered, getBitcoinUseCase()?.currentPrice)
    }

    private fun sortCryptoList(cryptoList: List<Crypto>): List<Crypto> {
        // Reorder cryptoList
        when (orderOption) {
            0 -> {
                // Ordered by change percentage
                return if (orderFilter == 0) {
                    // Order ascending
                    cryptoList.sortedBy { crypto -> crypto.marketCapRank }
                } else {
                    // Order descending
                    cryptoList.sortedByDescending { crypto -> crypto.marketCapRank }
                }
            }
            1 -> {
                // Ordered by symbol
                return if (orderFilter == 0) {
                    // Order ascending
                    cryptoList.sortedBy { crypto -> crypto.symbol }
                } else {
                    // Order descending
                    cryptoList.sortedByDescending { crypto -> crypto.symbol }
                }
            }
            2 -> {
                // Ordered by name
                return if (orderFilter == 0) {
                    // Order ascending
                    cryptoList.sortedBy { crypto -> crypto.name }
                } else {
                    // Order descending
                    cryptoList.sortedByDescending { crypto -> crypto.name }
                }
            }
            3 -> {
                // Ordered by price
                return if (orderFilter == 0) {
                    // Order ascending
                    cryptoList.sortedBy { crypto -> crypto.currentPrice }
                } else {
                    // Order descending
                    cryptoList.sortedByDescending { crypto -> crypto.currentPrice }
                }
            }
            4 -> {
                // Ordered by change percentage
                return if (orderFilter == 0) {
                    // Order ascending
                    cryptoList.sortedBy { crypto -> crypto.priceChangePercentage24h }
                } else {
                    // Order descending
                    cryptoList.sortedByDescending { crypto -> crypto.priceChangePercentage24h }
                }
            }
            else -> {
                return cryptoList
            }
        }
    }

    fun updateCryptoAlert(cryptoAlert: CryptoAlert) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { mRoom.modifyQuantityAlert(cryptoAlert) }
        }
    }

    fun addBanners() {
        var i = 0
        while (i <= cryptoList.size) {
            val adView = AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = resources.getString(R.string.ADMOB_BANNER_RECYCLERVIEW)
            }
            cryptoList.add(i, adView)
            i += Constants.ITEMS_PER_AD
        }
        loadBannerAds()
    }

    private fun loadBannerAds() {
        loadBannerAd(0)
    }

    private fun loadBannerAd(index: Int) {
        if (index >= cryptoList.size) {
            return
        }

        val item = cryptoList[index] as? AdView
            ?: throw ClassCastException("Expected item at index $index to be a banner ad ad.")

        // Set an AdListener on the AdView to wait for the previous banner ad to finish loading before loading the next ad in the items list.
        item.adListener = object : AdListener() {
            override fun onAdLoaded() {
                super.onAdLoaded()
                // The previous banner ad loaded successfully, call this method again to
                // load the next ad in the items list.
                loadBannerAd(index + Constants.ITEMS_PER_AD)
            }

            override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                // The previous banner ad failed to load. Call this method again to load
                // the next ad in the items list.
                val error = String.format(
                    "domain: %s, code: %d, message: %s",
                    loadAdError.domain, loadAdError.code, loadAdError.message
                )
                Log.e(
                    "FragmentMarket",
                    "The previous banner ad failed to load with error: "
                            + error
                            + ". Attempting to"
                            + " load the next banner ad in the items list."
                )
                loadBannerAd(index + Constants.ITEMS_PER_AD)
            }
        }

        // Load the banner ad.
        item.loadAd(AdRequest.Builder().build())
    }
}