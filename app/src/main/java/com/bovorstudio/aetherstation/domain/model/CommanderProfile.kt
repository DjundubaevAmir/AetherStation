package com.bovorstudio.aetherstation.domain.model

data class CommanderProfile(
    val id: Long,
    val callsign: String,
    val avatarId: Int,
    val totalMissions: Int = 0,
    val totalVictories: Int = 0,
    val bestScore: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val rankTitle: String
        get() = when {
            totalVictories >= 5 || bestScore >= 6000 -> "Адмирал флота"
            totalVictories >= 3 || bestScore >= 4000 -> "Коммандер сектора"
            totalVictories >= 1 || bestScore >= 2500 -> "Капитан станции"
            totalMissions >= 2 -> "Лейтенант орбиты"
            else -> "Кадет Bovor"
        }
}

data class CommanderAvatar(
    val id: Int,
    val code: String,
    val label: String,
    val accentHex: Long
)

object CommanderAvatars {
    val all = listOf(
        CommanderAvatar(0, "ORB", "Орбита", 0xFF22D3EE),
        CommanderAvatar(1, "SOL", "Гелиос", 0xFFF59E0B),
        CommanderAvatar(2, "BIO", "Эдем", 0xFF10B981),
        CommanderAvatar(3, "VEX", "Вектор", 0xFFA78BFA),
        CommanderAvatar(4, "ARS", "Арес", 0xFFEF4444),
        CommanderAvatar(5, "NVA", "Нова", 0xFF38BDF8)
    )

    fun byId(id: Int): CommanderAvatar = all.find { it.id == id } ?: all.first()
}
