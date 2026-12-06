package com.adversegecko3.cryptofication.data

import android.content.Context
import androidx.core.content.edit
import com.adversegecko3.cryptofication.R
import com.adversegecko3.cryptofication.utilities.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class Preferences @Inject constructor(@ApplicationContext private val context: Context) {

    private val userPrefs = context.getSharedPreferences(
        context.getString(R.string.PREFERENCES), Context.MODE_PRIVATE
    )!!

    fun getCurrency(): String {
        return userPrefs.getString(Constants.PREF_CURRENCY, "usd")!!
    }

    fun getScheme(): Boolean {
        return userPrefs.getBoolean(Constants.PREF_SCHEME, true)
    }

    fun getFilterOption(): String {
        return userPrefs.getString(Constants.PREF_FILTER_OPTION, "0")!!
    }

    fun getFilterOrder(): String {
        return userPrefs.getString(Constants.PREF_FILTER_ORDER, "0")!!
    }

    fun getItemsPerPage(): String {
        return userPrefs.getString(Constants.PREF_ITEMS_PAGE, "100")!!
    }

    fun getScrollOnPageChanged(): Boolean {
        return userPrefs.getBoolean(Constants.PREF_SCROLL_ON_PAGE_CHANGED, true)
    }

    fun getAlertEnabled(): Boolean {
        return userPrefs.getBoolean(Constants.PREF_ALERT_ENABLED, false)
    }

    fun getAlertTime(): String {
        return userPrefs.getString(Constants.PREF_ALERT_TIME, "00:00")!!
    }

    fun getFirstRun(): Boolean {
        return userPrefs.getBoolean(Constants.PREF_FIRST_RUN, true)
    }

    fun hasSavedAlerts(): Boolean {
        return userPrefs.getBoolean(Constants.PREF_DB_HAS_ITEMS, false)
    }

    fun getCurrencySymbol(): String {
        return when (getCurrency()) {
            "eur" -> context.getString(R.string.CURRENCY_EURO)
            "usd" -> context.getString(R.string.CURRENCY_DOLLAR)
            else -> context.getString(R.string.CURRENCY_DOLLAR)
        }
    }

    fun setCurrency(currency: String?) {
        userPrefs
            .edit {
                putString(Constants.PREF_CURRENCY, currency)
            }
    }

    fun setScheme(scheme: Boolean) {
        userPrefs
            .edit {
                putBoolean(Constants.PREF_SCHEME, scheme)
            }
    }

    fun setFilterOption(filterOption: String?) {
        userPrefs
            .edit {
                putString(Constants.PREF_FILTER_OPTION, filterOption)
            }
    }

    fun setFilterOrder(filterOrder: String?) {
        userPrefs
            .edit {
                putString(Constants.PREF_FILTER_ORDER, filterOrder)
            }
    }

    fun setItemsPerPage(itemsPage: String?) {
        userPrefs
            .edit {
                putString(Constants.PREF_ITEMS_PAGE, itemsPage)
            }
    }

    fun setScrollOnPageChanged(scrollOnPageChanged: Boolean) {
        userPrefs
            .edit {
                putBoolean(Constants.PREF_SCROLL_ON_PAGE_CHANGED, scrollOnPageChanged)
            }
    }

    fun setAlertEnabled(alertEnabled: Boolean) {
        userPrefs
            .edit {
                putBoolean(Constants.PREF_ALERT_ENABLED, alertEnabled)
            }
    }

    fun setAlertTime(alertTime: String) {
        userPrefs
            .edit {
                putString(Constants.PREF_ALERT_TIME, alertTime)
            }
    }

    fun setFirstRun(firstRun: Boolean) {
        userPrefs
            .edit {
                putBoolean(Constants.PREF_FIRST_RUN, firstRun)
            }
    }

    fun setDBHasItems(dbHasItems: Boolean) {
        userPrefs
            .edit {
                putBoolean(Constants.PREF_DB_HAS_ITEMS, dbHasItems)
            }
    }
}