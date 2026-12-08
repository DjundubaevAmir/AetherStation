package com.bovorstudio.aetherstation.data.repository

import com.bovorstudio.aetherstation.data.local.PreferencesManager
import com.bovorstudio.aetherstation.data.local.dao.CommanderDao
import com.bovorstudio.aetherstation.data.local.entity.CommanderProfileEntity
import com.bovorstudio.aetherstation.data.mapper.GameMappers.toDomain
import com.bovorstudio.aetherstation.data.security.PasswordHasher
import com.bovorstudio.aetherstation.domain.model.CommanderProfile
import com.bovorstudio.aetherstation.domain.repository.AuthRepository
import com.bovorstudio.aetherstation.domain.repository.AuthResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl(
    private val commanderDao: CommanderDao,
    private val preferences: PreferencesManager
) : AuthRepository {

    override fun observeAllCommanders(): Flow<List<CommanderProfile>> {
        return commanderDao.observeAll().map { list -> list.map { it.toDomain() } }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeActiveCommander(): Flow<CommanderProfile?> {
        return preferences.activeCommanderIdFlow.flatMapLatest { id ->
            if (id == null) {
                flowOf(null)
            } else {
                commanderDao.observeById(id).map { it?.toDomain() }
            }
        }
    }

    override suspend fun getActiveCommanderId(): Long? {
        val id = preferences.getActiveCommanderId() ?: return null
        return if (commanderDao.getById(id) != null) id else {
            preferences.setActiveCommanderId(null)
            null
        }
    }

    override suspend fun register(callsign: String, password: String, avatarId: Int): AuthResult {
        val trimmed = callsign.trim()
        if (trimmed.length < 3) {
            return AuthResult.Error("Позывной должен содержать минимум 3 символа.")
        }
        if (password.length < 4) {
            return AuthResult.Error("Пароль должен содержать минимум 4 символа.")
        }
        if (commanderDao.getByCallsign(trimmed) != null) {
            return AuthResult.Error("Командир с позывным «$trimmed» уже зарегистрирован.")
        }

        val entity = CommanderProfileEntity(
            callsign = trimmed,
            passwordHash = PasswordHasher.hash(password),
            avatarId = avatarId
        )
        val newId = commanderDao.insert(entity)
        preferences.setActiveCommanderId(newId)
        val saved = commanderDao.getById(newId)!!
        return AuthResult.Success(saved.toDomain())
    }

    override suspend fun login(callsign: String, password: String): AuthResult {
        val trimmed = callsign.trim()
        if (trimmed.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("Введите позывной и пароль.")
        }
        val entity = commanderDao.getByCallsign(trimmed)
            ?: return AuthResult.Error("Профиль «$trimmed» не найден.")
        if (!PasswordHasher.verify(password, entity.passwordHash)) {
            return AuthResult.Error("Неверный пароль доступа.")
        }
        preferences.setActiveCommanderId(entity.id)
        return AuthResult.Success(entity.toDomain())
    }

    override suspend fun logout() {
        preferences.setActiveCommanderId(null)
    }
}
