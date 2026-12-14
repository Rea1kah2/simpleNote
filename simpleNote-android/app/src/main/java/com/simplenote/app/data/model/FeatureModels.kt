package com.simplenote.app.data.model

data class BookmarkPreset(
    val id: String,
    val title: String,
    val amount: Long,
    val categoryId: String,
    val categoryName: String,
    val categoryIcon: String,
    val note: String = "",
    val type: String = "expense",
    val updatedAt: String? = null,
    val deletedAt: String? = null,
    val isDirty: Boolean = false
)

data class BudgetConfig(
    val monthlyTotalBudget: Long = 0L,
    val categoryBudgets: Map<String, Long> = emptyMap(),
    val updatedAt: String? = null,
    val isDirty: Boolean = false
)

data class AuthUser(
    val id: String,
    val email: String,
    val provider: String = "email",
    val displayName: String = "",
    val avatarUrl: String? = null
)

data class AuthSession(
    val accessToken: String,
    val refreshToken: String = "",
    val expiresAtEpochSec: Long = 0L,
    val user: AuthUser
)

data class UserProfile(
    val id: String,
    val email: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val authProvider: String = "email",
    val isAdmin: Boolean = false
)

data class DeviceSessionInfo(
    val id: String,
    val deviceId: String,
    val deviceName: String,
    val platform: String,
    val lastActiveAt: String,
    val revokedAt: String? = null
)

data class DailySignupPoint(
    val date: String,
    val count: Int
)

data class AdminStats(
    val totalUsers: Int = 0,
    val verifiedUsers: Int = 0,
    val active7d: Int = 0,
    val platformBreakdown: Map<String, Int> = emptyMap(),
    val dailySignups: List<DailySignupPoint> = emptyList(),
    val generatedAt: String = ""
)
