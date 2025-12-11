package com.example.food_order.model

data class CartItem(
    var foodName: String?=null,
    var foodImage: String?=null,
    var foodDescription: String?=null,
    var foodPrice: String?=null,
    var foodQuantity: Int?=null,
    var foodIngredient: String?=null
)
