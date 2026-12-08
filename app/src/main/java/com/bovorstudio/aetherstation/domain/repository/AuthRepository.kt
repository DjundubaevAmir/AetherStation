package com.bovorstudio.aetherstation.domain.repository

import com.bovorstudio.aetherstation.domain.model.CommanderProfile
import kotlinx.coroutines.flow.Flow

sealed interface AuthResult {
    data class Success(val profile: CommanderProfile) : AuthResult
    data class Error(val message: String) : AuthResult
}

interface AuthRepository {
    fun observeAllCommanders(): Flow<List<CommanderProfile>>
    fun observeActiveCommander(): Flow<CommanderProfile?>
    suspend fun getActiveCommanderId(): Long?
    suspend fun register(callsign: String, password: String, avatarId: Int): AuthResult
    suspend fun login(callsign: String, password: String): AuthResult
    suspend fun logout()
}
