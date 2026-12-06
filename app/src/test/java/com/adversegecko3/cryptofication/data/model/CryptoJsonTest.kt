package com.adversegecko3.cryptofication.data.model

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

class CryptoJsonTest {
    @Test
    fun `maps CoinGecko market fields to Kotlin properties`() {
        val json = """
            {
              "id": "bitcoin",
              "symbol": "btc",
              "name": "Bitcoin",
              "image": "https://example.com/bitcoin.png",
              "current_price": 62250.5,
              "market_cap_rank": 1,
              "high_24h": 63000.0,
              "low_24h": 61000.0,
              "price_change_24h": -500.5,
              "price_change_percentage_24h": -0.8,
              "sparkline_in_7d": { "price": [61000.0, 62250.5] }
            }
        """.trimIndent()

        val crypto = Gson().fromJson(json, Crypto::class.java)

        assertEquals(62250.5, crypto.currentPrice, 0.0)
        assertEquals(1, crypto.marketCapRank)
        assertEquals(63000.0, crypto.high24h, 0.0)
        assertEquals(61000.0, crypto.low24h, 0.0)
        assertEquals(-500.5, crypto.priceChange24h, 0.0)
        assertEquals(-0.8, crypto.priceChangePercentage24h, 0.0)
        assertEquals(listOf(61000.0, 62250.5), crypto.sparklineIn7d?.price)
    }
}
