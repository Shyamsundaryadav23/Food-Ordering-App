package com.example.food_order.model

data class UserModel(
    val username: String ?= null,
    val email: String ?= null,
    val password: String ?= null,
    val phone : String ?= null,
    val address : String ?= null,
)
