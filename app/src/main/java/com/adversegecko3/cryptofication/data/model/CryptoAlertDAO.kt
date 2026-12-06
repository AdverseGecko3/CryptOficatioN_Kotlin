package com.adversegecko3.cryptofication.data.model

import androidx.room.*

@Dao
interface CryptoAlertDAO {
    @Query("SELECT * FROM alert_crypto")
    suspend fun getAll(): List<CryptoAlert>

    @Query("SELECT * FROM alert_crypto WHERE id = :id")
    suspend fun getSingleAlert(id: String): CryptoAlert?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(cryptoAlert: CryptoAlert): Long

    @Query("UPDATE alert_crypto SET quantity = :quantity WHERE id = :id")
    suspend fun updateQuantity(id: String, quantity: Double): Int

    @Query("UPDATE alert_crypto SET symbol = :symbol, current_price = :price WHERE id = :id")
    suspend fun updateMarketData(id: String, symbol: String, price: Double): Int

    @Delete
    suspend fun delete(cryptoAlert: CryptoAlert): Int
}