package com.example.data

import kotlinx.coroutines.flow.Flow

class TradeRepository(private val tradeDao: TradeDao) {
    val allTrades: Flow<List<Trade>> = tradeDao.getAllTrades()

    suspend fun getTradeById(id: Int): Trade? {
        return tradeDao.getTradeById(id)
    }

    suspend fun insert(trade: Trade) {
        tradeDao.insertTrade(trade)
    }

    suspend fun update(trade: Trade) {
        tradeDao.updateTrade(trade)
    }

    suspend fun deleteById(id: Int) {
        tradeDao.deleteTradeById(id)
    }
}
