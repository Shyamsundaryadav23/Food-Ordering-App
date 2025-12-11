//package com.example.food_order
//
//import android.os.Bundle
//import android.util.Log
//import android.widget.Toast
//import androidx.activity.enableEdgeToEdge
//import androidx.appcompat.app.AppCompatActivity
//import com.example.food_order.Fragment.CongratsBottomSheetFragment
//import com.example.food_order.databinding.ActivityPayoutBinding
//import com.example.food_order.model.OrderDetails
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.database.DataSnapshot
//import com.google.firebase.database.DatabaseError
//import com.google.firebase.database.FirebaseDatabase
//import com.google.firebase.database.ValueEventListener
//
//class PayoutActivity : AppCompatActivity() {
//    private lateinit var binding: ActivityPayoutBinding
//    private lateinit var auth: FirebaseAuth
//    private lateinit var name: String
//    private lateinit var address: String
//    private lateinit var phone: String
//    private lateinit var totalAmount: String
//    private lateinit var foodItemName: ArrayList<String>
//    private lateinit var foodItemPrice: ArrayList<String>
//    private lateinit var foodItemImage: ArrayList<String>
//    private lateinit var foodItemDescription: ArrayList<String>
//    private lateinit var foodItemIngredient: ArrayList<String>
//    private lateinit var foodItemQuantity: ArrayList<Int>
//    private lateinit var database: FirebaseDatabase
//    private lateinit var userId: String
//
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        binding= ActivityPayoutBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//
//        // Intialize Firebase
//        auth = FirebaseAuth.getInstance()
//        database = FirebaseDatabase.getInstance()
//
//        // Get User details from firebase
//        val intent = intent
//        foodItemName = intent.getStringArrayListExtra("FoodItemName") as ArrayList<String>
//        foodItemPrice = intent.getStringArrayListExtra("FoodItemPrice") as ArrayList<String>
//        foodItemImage = intent.getStringArrayListExtra("FoodItemImage") as ArrayList<String>
//        foodItemDescription = intent.getStringArrayListExtra("FoodItemDescription") as ArrayList<String>
//        foodItemIngredient = intent.getStringArrayListExtra("FoodItemIngredient") as ArrayList<String>
//        foodItemQuantity = intent.getIntegerArrayListExtra("FoodItemQuantity") ?: arrayListOf()
//
//
//        Log.d("PayoutActivity", "Prices: ${foodItemPrice.size}, Quantities: ${foodItemQuantity.size}")
//
//
//        totalAmount = calculateTotalAmount().toString() + "$"
//     //   binding.totalAmount.setText(totalAmount)
//
//
//        // Set User Data
//        setUserData()
//        binding.backButton.setOnClickListener { finish() }
//        binding.playmyorderbtn.setOnClickListener{
//
//            // Get data from textview
//            name = binding.name.text.toString().trim()
//            address = binding.address.text.toString().trim()
//            phone = binding.phone.text.toString().trim()
//            if(name.isBlank()&&address.isBlank()&&phone.isBlank())
//            {
//                Toast.makeText(this,"Please Fill All Details",Toast.LENGTH_SHORT).show()
//            }
//            else{
//                placeOrder()
//            }
//        }
//
//    }
//
//    private fun placeOrder() {
//        userId = auth.currentUser?.uid?:""
//        val time = System.currentTimeMillis()
//        val itemPushKey = database.reference.child("OrderDetails").push().key
//        val orderDetails = OrderDetails(
//            userUid = userId,
//            userName = name,
//            foodNames = foodItemName,
//            foodImages = foodItemImage,
//            foodPrices = foodItemPrice,
//            foodQuantities = foodItemQuantity,
//            address = address,
//            totalPrice = totalAmount,
//            phoneNumber = phone,
//            orderAccepted = false,
//            paymentReceived = false,
//            itemPushKey = itemPushKey,
//            currentTime = time
//        )
//        val orderRef = database.reference.child("OrderDetails").child(itemPushKey!!)
//        orderRef.setValue(orderDetails)
//            .addOnSuccessListener {
//                val bottomSheetFragment = CongratsBottomSheetFragment()
//                bottomSheetFragment.show(supportFragmentManager, bottomSheetFragment.tag)
//                removeItemFromCart()
//                addOrderToHistory(orderDetails)
//            }
//            .addOnFailureListener {
//                Toast.makeText(this, "Failed to place order", Toast.LENGTH_SHORT).show()
//            }
//    }
//
//    private fun addOrderToHistory(orderDetails: OrderDetails) {
//        val orderHistoryRef = database.reference.child("user").child(userId).child("OrderHistory")
//        orderHistoryRef.push().setValue(orderDetails).addOnSuccessListener {
//        }
//    }
//
//    private fun removeItemFromCart() {
//        val cartItemRef = database.reference.child("user").child(userId).child("CartItem")
//        cartItemRef.removeValue()
//    }
//
//    private fun calculateTotalAmount(): Int  {
//        var totalPrice = 0
//        for (i in 0 until foodItemPrice.size) {
//            val price = foodItemPrice[i]
//            val lastChar = price.last()
//            val priceIntValue = if (lastChar == '$') {
//                price.dropLast(1).toInt()
//            } else {
//                price.toInt()
//            }
//            val quantity = foodItemQuantity[i]
//            totalPrice += priceIntValue * quantity
//        }
//        return totalPrice
//    }
//
//    private fun setUserData() {
//       val user = auth.currentUser
//       if(user!=null){
//           val userId = user.uid
//           val userRef = database.reference.child("user").child(userId)
//           userRef.addListenerForSingleValueEvent(object : ValueEventListener {
//               override fun onDataChange(snapshot: DataSnapshot) {
//                   if (snapshot.exists()) {
//                       val names = snapshot.child("name").getValue(String::class.java) ?: ""
//                       val addresss = snapshot.child("address").getValue(String::class.java) ?: ""
//                       val phones = snapshot.child("phone").getValue(String::class.java) ?: ""
//                       binding.apply {
//                           name.setText(names)
//                           address.setText(addresss)
//                           phone.setText(phones)
//                       }
//                   }
//
//               }
//
//               override fun onCancelled(error: DatabaseError) {
//                   TODO("Not yet implemented")
//               }
//
//           })
//       }
//    }
//}

package com.example.food_order

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.food_order.Fragment.CongratsBottomSheetFragment
import com.example.food_order.databinding.ActivityPayoutBinding
import com.example.food_order.model.CartItem
import com.example.food_order.model.OrderDetails
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class PayoutActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPayoutBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var userId: String

    private lateinit var name: String
    private lateinit var address: String
    private lateinit var phone: String
    private lateinit var totalAmount: String

    private val cartItems = mutableListOf<CartItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        userId = auth.currentUser?.uid ?: ""

        // Retrieve temporary cart from Firebase
        val tempKey = intent.getStringExtra("tempOrderKey")
        if (tempKey == null) {
            Toast.makeText(this, "Order key missing", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val tempRef = database.reference.child("tempOrders").child(tempKey)
        tempRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                cartItems.clear()
                cartItems.addAll(snapshot.children.mapNotNull { it.getValue(CartItem::class.java) })

                if (cartItems.isEmpty()) {
                    Toast.makeText(this@PayoutActivity, "Cart is empty", Toast.LENGTH_SHORT).show()
                    finish()
                    return
                }

                totalAmount = calculateTotalAmount(cartItems).toString() + "$"
                binding.totalAmount.setText(totalAmount)

                Log.d("PayoutActivity", "Loaded ${cartItems.size} cart items")
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@PayoutActivity, "Failed to load order", Toast.LENGTH_SHORT).show()
            }
        })

        // Load user details
        setUserData()

        binding.backButton.setOnClickListener { finish() }

        binding.playmyorderbtn.setOnClickListener {
            name = binding.name.text.toString().trim()
            address = binding.address.text.toString().trim()
            phone = binding.phone.text.toString().trim()

            if (name.isBlank() || address.isBlank() || phone.isBlank()) {
                Toast.makeText(this, "Please Fill All Details", Toast.LENGTH_SHORT).show()
            } else {
                placeOrder()
            }
        }
    }

    private fun placeOrder() {
        val foodNames = cartItems.map { it.foodName ?: "" }
        val foodPrices = cartItems.map { it.foodPrice ?: "" }
        val foodImages = cartItems.map { it.foodImage ?: "" }
        val foodQuantities = cartItems.map { it.foodQuantity ?: 1 }

        val time = System.currentTimeMillis()
        val itemPushKey = database.reference.child("OrderDetails").push().key

        val orderDetails = OrderDetails(
            userUid = userId,
            userName = name,
            foodNames = ArrayList(foodNames),
            foodImages = ArrayList(foodImages),
            foodPrices = ArrayList(foodPrices),
            foodQuantities = ArrayList(foodQuantities),
            address = address,
            totalPrice = totalAmount,
            phoneNumber = phone,
            orderAccepted = false,
            paymentReceived = false,
            itemPushKey = itemPushKey,
            currentTime = time
        )

        val orderRef = database.reference.child("OrderDetails").child(itemPushKey!!)
        orderRef.setValue(orderDetails)
            .addOnSuccessListener {
                val bottomSheetFragment = CongratsBottomSheetFragment()
                bottomSheetFragment.show(supportFragmentManager, bottomSheetFragment.tag)
                removeItemFromCart()
                addOrderToHistory(orderDetails)
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to place order", Toast.LENGTH_SHORT).show()
            }
    }

    private fun calculateTotalAmount(items: List<CartItem>): Int {
        var totalPrice = 0
        for (item in items) {
            val price = item.foodPrice ?: "0"
            val numericPrice = price.replace("$", "").toIntOrNull() ?: 0
            totalPrice += numericPrice * (item.foodQuantity ?: 1)
        }
        return totalPrice
    }

    private fun setUserData() {
        val user = auth.currentUser
        if (user != null) {
            val userRef = database.reference.child("user").child(user.uid)
            userRef.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val names = snapshot.child("name").getValue(String::class.java) ?: ""
                        val addresss = snapshot.child("address").getValue(String::class.java) ?: ""
                        val phones = snapshot.child("phone").getValue(String::class.java) ?: ""
                        binding.apply {
                            name.setText(names)
                            address.setText(addresss)
                            phone.setText(phones)
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })
        }
    }

    private fun addOrderToHistory(orderDetails: OrderDetails) {
        val orderHistoryRef = database.reference.child("user").child(userId).child("OrderHistory")
        orderHistoryRef.push().setValue(orderDetails)
    }

    private fun removeItemFromCart() {
        database.reference.child("user").child(userId).child("CartItem").removeValue()
        database.reference.child("tempOrders").child(userId).removeValue() // clean temp
    }
}
