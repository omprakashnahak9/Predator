package com.hackathon.predator.data.repository

import com.hackathon.predator.data.local.AlertDao
import com.hackathon.predator.data.model.Alert
import kotlinx.coroutines.flow.Flow

class AlertRepository(private val alertDao: AlertDao) {
    
    fun getAllAlerts(): Flow<List<Alert>> = alertDao.getAllAlerts()

    suspend fun getAlertById(alertId: Int): Alert? = alertDao.getAlertById(alertId)

    suspend fun insertAlert(alert: Alert) = alertDao.insertAlert(alert)

    suspend fun insertAlerts(alerts: List<Alert>) = alertDao.insertAlerts(alerts)

    suspend fun updateAlert(alert: Alert) = alertDao.updateAlert(alert)

    suspend fun deleteAlert(alert: Alert) = alertDao.deleteAlert(alert)

    suspend fun markAsRead(alertId: Int) = alertDao.markAsRead(alertId)
}
