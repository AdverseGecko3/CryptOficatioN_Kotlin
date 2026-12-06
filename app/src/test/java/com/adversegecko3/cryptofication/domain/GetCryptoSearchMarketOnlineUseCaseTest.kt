package com.adversegecko3.cryptofication.domain

import com.adversegecko3.cryptofication.data.model.CryptoSearch
import com.adversegecko3.cryptofication.data.repos.CryptoRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GetCryptoSearchMarketOnlineUseCaseTest {
    private val repository = mockk<CryptoRepository>()
    private val search = GetCryptoSearchMarketOnlineUseCase(repository)

    @Test
    fun `returns the matching coins in repository order`() = runBlocking {
        val coins = listOf(
            CryptoSearch("bitcoin", "Bitcoin", "BTC", "", 1),
            CryptoSearch("bitcoin-cash", "Bitcoin Cash", "BCH", "", 20)
        )
        coEvery { repository.getAllCryptoSearchMarket("bit") } returns coins

        assertEquals(CryptoSearchResult.Matches(coins), search("bit"))
    }

    @Test
    fun `returns the query when a completed search has no matches`() = runBlocking {
        coEvery { repository.getAllCryptoSearchMarket("xyz") } returns emptyList()

        assertEquals(CryptoSearchResult.NoMatches("xyz"), search("xyz"))
    }

    @Test
    fun `distinguishes an unavailable search from no matches`() = runBlocking {
        coEvery { repository.getAllCryptoSearchMarket("btc") } returns null

        assertNull(search("btc"))
    }
}
