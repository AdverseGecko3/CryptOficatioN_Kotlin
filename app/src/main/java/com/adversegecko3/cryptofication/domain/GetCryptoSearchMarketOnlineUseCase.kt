package com.adversegecko3.cryptofication.domain

import com.adversegecko3.cryptofication.data.model.CryptoSearch
import com.adversegecko3.cryptofication.data.repos.CryptoRepository
import javax.inject.Inject

sealed interface CryptoSearchResult {
    data class Matches(val coins: List<CryptoSearch>) : CryptoSearchResult
    data class NoMatches(val query: String) : CryptoSearchResult
}

class GetCryptoSearchMarketOnlineUseCase @Inject constructor(
    private val repository: CryptoRepository
) {
    // A null response means the search could not be completed.
    suspend operator fun invoke(query: String): CryptoSearchResult? {
        val coins = repository.getAllCryptoSearchMarket(query) ?: return null
        return if (coins.isEmpty()) {
            CryptoSearchResult.NoMatches(query)
        } else {
            CryptoSearchResult.Matches(coins)
        }
    }
}
