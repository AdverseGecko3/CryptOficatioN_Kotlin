package com.adversegecko3.cryptofication.data.repos

import com.adversegecko3.cryptofication.data.model.Crypto
import com.adversegecko3.cryptofication.data.model.CryptoAlert
import com.adversegecko3.cryptofication.data.model.CryptoAlertDAO
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class CryptoAlertRepositoryTest {
    private val dao = mockk<CryptoAlertDAO>()
    private val repository = CryptoAlertRepository(dao)

    @Test
    fun `extra Bitcoin quote is ignored after Bitcoin was removed`() = runBlocking {
        val saved = CryptoAlert("ethereum", "ETH", 100.0, 3.0)
        coEvery { dao.updateMarketData("ethereum", "ETH", 120.0) } returns 1

        val updated = repository.refreshPrices(
            listOf(saved), listOf(quote("bitcoin", "BTC", 60_000.0), quote("ethereum", "ETH", 120.0))
        )

        assertEquals(listOf(saved.copy(currentPrice = 120.0)), updated)
        coVerify(exactly = 1) { dao.updateMarketData("ethereum", "ETH", 120.0) }
        coVerify(exactly = 0) { dao.updateMarketData("bitcoin", any(), any()) }
    }

    @Test
    fun `partial unordered quotes preserve saved quantities and unmatched alerts`() = runBlocking {
        val first = CryptoAlert("ethereum", "eth", 100.0, 3.0)
        val missing = CryptoAlert("cardano", "ADA", 1.0, 20.0)
        val bitcoin = CryptoAlert("bitcoin", "BTC", 50_000.0, 0.25)
        coEvery { dao.updateMarketData("bitcoin", "BTC", 60_000.0) } returns 1
        coEvery { dao.updateMarketData("ethereum", "ETH", 120.0) } returns 1

        val updated = repository.refreshPrices(
            listOf(first, missing, bitcoin),
            listOf(quote("bitcoin", "BTC", 60_000.0), quote("ethereum", "ETH", 120.0))
        )

        assertEquals(
            listOf(first.copy(symbol = "ETH", currentPrice = 120.0), missing,
                bitcoin.copy(currentPrice = 60_000.0)),
            updated
        )
        coVerify(exactly = 0) { dao.updateMarketData("cardano", any(), any()) }
    }

    private fun quote(id: String, symbol: String, price: Double) =
        Crypto(id, id, symbol, "", price, 1, price, price, 0.0, 0.0)
}
