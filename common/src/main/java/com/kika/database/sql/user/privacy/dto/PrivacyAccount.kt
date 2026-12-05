package com.kika.database.sql.user.privacy.dto

data class PrivacyAccount(
    val id: Long,
    val bag: Boolean,
    val activity: Boolean,
    val lastActivity: Boolean
)
