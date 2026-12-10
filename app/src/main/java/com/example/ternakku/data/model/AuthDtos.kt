package com.example.ternakku.data.model

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class UserDto(
    val id: String,
    val username: String
)

data class LoginResponseDto(
    val message: String,
    val token: String,
    val user: UserDto
)
