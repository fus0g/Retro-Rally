package com.car

import kotlinx.serialization.Serializable
import org.bson.types.ObjectId

@Serializable
data class User(
    val id: String = ObjectId().toString(),
    var userName: String,
    var name: String,
    var email: String,
    var password: String,
    var isVerified: Boolean = false
)

@Serializable
data class LoginUserEmail(
    val email: String,
    val password: String
)

@Serializable
data class UserName(
    val userName: String
)

@Serializable
data class Email(
    val email: String
)

@Serializable
data class HighScore(
    val id: String = ObjectId().toString(),
    val email: String,
    val score: Double,
)

@Serializable
data class HighScoreTransfer(
    val score: Double
)