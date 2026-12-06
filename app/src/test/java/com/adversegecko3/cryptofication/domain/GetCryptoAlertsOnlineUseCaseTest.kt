package com.adversegecko3.cryptofication.domain

import android.util.Log
import com.adversegecko3.cryptofication.data.model.Crypto
import com.adversegecko3.cryptofication.data.model.CryptoAlert
import com.adversegecko3.cryptofication.data.model.CryptoSparkline
import com.adversegecko3.cryptofication.data.repos.CryptoAlertRepository
import com.adversegecko3.cryptofication.data.repos.CryptoProvider
import com.adversegecko3.cryptofication.data.repos.CryptoRepository
import io.mockk.MockKAnnotations
import io.mockk.coEvery
import io.mockk.impl.annotations.RelaxedMockK
import kotlinx.coroutines.runBlocking
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetCryptoAlertsOnlineUseCaseTest {

    @RelaxedMockK
    private lateinit var repository: CryptoRepository

    @RelaxedMockK
    private lateinit var cryptoProvider: CryptoProvider

    @RelaxedMockK
    private lateinit var mRoom: CryptoAlertRepository

    lateinit var getCryptoAlertsOnlineUseCase: GetCryptoAlertsOnlineUseCase

    @Before
    fun onBefore() {
        MockKAnnotations.init(this)
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        getCryptoAlertsOnlineUseCase =
            GetCryptoAlertsOnlineUseCase(repository, cryptoProvider, mRoom)
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    @Test
    fun `When the API returns an empty list`() = runBlocking {
        //Given
        coEvery { repository.getAllCryptoAlerts() } returns emptyList()

        //When
        val response = getCryptoAlertsOnlineUseCase()

        //Then
        assertEquals(emptyList<Crypto>(), response)
    }

    @Test
    fun `When the API returns a list with BTC`() = runBlocking {
        //Given
        val list = listOf(
            Crypto(
                "dogecoin", "dogecoin", "DOGE", "", 0.13,
                10, 0.13, 0.13, 0.000255,
                5.0, CryptoSparkline(listOf(0.13))
            ),
            Crypto(
                "shiba-inu", "shiba-inu", "SHIB", "", 0.000012,
                10, 0.000012, 0.000012, 0.0000001,
                5.0, CryptoSparkline(listOf(0.000012))
            ),
            Crypto(
                "bitcoin", "bitcoin", "BTC", "", 20500.0,
                1, 20500.0, 20500.0, 100.0,
                5.0, CryptoSparkline(listOf(20500.0))
            ),
            Crypto(
                "troy", "troy", "TROY", "", 0.0035,
                1, 0.0035, 0.0035, 0.00005,
                5.0, CryptoSparkline(listOf(0.0035))
            )
        )
        coEvery { repository.getAllCryptoAlerts() } returns list
        coEvery { mRoom.getAllAlerts() } returns listOf(CryptoAlert("bitcoin", "BTC"))

        val response = getCryptoAlertsOnlineUseCase()

        assertEquals(list, response)
        verify { cryptoProvider.cryptoBitcoin = list[2] }
        verify { cryptoProvider.cryptosAlerts = list }
    }

    @Test
    fun `When the API returns a list without BTC`() = runBlocking {
        //Given
        val list = listOf(
            Crypto(
                "dogecoin", "dogecoin", "DOGE", "", 0.13,
                10, 0.13, 0.13, 0.000255,
                5.0, CryptoSparkline(listOf(0.13))
            ),
            Crypto(
                "shiba-inu", "shiba-inu", "SHIB", "", 0.000012,
                10, 0.000012, 0.000012, 0.0000001,
                5.0, CryptoSparkline(listOf(0.000012))
            ),
            Crypto(
                "troy", "troy", "TROY", "", 0.0035,
                1, 0.0035, 0.0035, 0.00005,
                5.0, CryptoSparkline(listOf(0.0035))
            )
        )
        coEvery { repository.getAllCryptoAlerts() } returns list
        coEvery { mRoom.getAllAlerts() } returns emptyList()

        val response = getCryptoAlertsOnlineUseCase()

        assertEquals(list, response)
        verify(exactly = 0) { cryptoProvider.cryptoBitcoin = any() }
        verify { cryptoProvider.cryptosAlerts = list }
    }
}