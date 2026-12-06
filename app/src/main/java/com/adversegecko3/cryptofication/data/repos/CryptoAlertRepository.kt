package com.adversegecko3.cryptofication.data.repos

import com.adversegecko3.cryptofication.data.model.Crypto
import com.adversegecko3.cryptofication.data.model.CryptoAlert
import com.adversegecko3.cryptofication.data.model.CryptoAlertDAO
import javax.inject.Inject

class CryptoAlertRepository @Inject constructor(private val dao: CryptoAlertDAO) {

    suspend fun getAllAlerts(): List<CryptoAlert> = dao.getAll()

    suspend fun getSingleAlert(id: String): CryptoAlert? = dao.getSingleAlert(id)

    suspend fun insertAlert(cryptoAlert: CryptoAlert) = dao.insert(cryptoAlert)

    suspend fun modifyQuantityAlert(cryptoAlert: CryptoAlert) =
        dao.updateQuantity(cryptoAlert.id, cryptoAlert.quantity)

    suspend fun refreshPrices(alerts: List<CryptoAlert>, quotes: List<Crypto>): List<CryptoAlert> {
        val quotesById = quotes.associateBy { it.id }
        return alerts.map { alert ->
            val quote = quotesById[alert.id] ?: return@map alert
            dao.updateMarketData(alert.id, quote.symbol, quote.currentPrice)
            alert.copy(symbol = quote.symbol, currentPrice = quote.currentPrice)
        }
    }

    suspend fun deleteAlert(cryptoAlert: CryptoAlert) = dao.delete(cryptoAlert)
}