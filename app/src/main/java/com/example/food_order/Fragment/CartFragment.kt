//package com.example.food_order.Fragment
//
//import android.content.Intent
//import android.os.Bundle
//import android.util.Log
//import androidx.fragment.app.Fragment
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.Toast
//import androidx.recyclerview.widget.LinearLayoutManager
//import com.example.food_order.Adapter.CartAdapter
//import com.example.food_order.PayoutActivity
//import com.example.food_order.databinding.FragmentCartBinding
//import com.example.food_order.model.CartItem
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.database.DataSnapshot
//import com.google.firebase.database.DatabaseError
//import com.google.firebase.database.DatabaseReference
//import com.google.firebase.database.FirebaseDatabase
//import com.google.firebase.database.ValueEventListener
//import kotlin.jvm.java
//
//class CartFragment : Fragment() {
//    private lateinit var binding: FragmentCartBinding
//    private lateinit var auth: FirebaseAuth
//    private lateinit var database: FirebaseDatabase
//    private lateinit var foodNames: MutableList<String>
//    private lateinit var foodPrices: MutableList<String>
//    private lateinit var foodDescriptions: MutableList<String>
//    private lateinit var foodImageUri: MutableList<String>
//    private lateinit var foodIngredients: MutableList<String>
//    private lateinit var quantity: MutableList<Int>
//    private lateinit var userId: String
//    private lateinit var adapter: CartAdapter
//
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//    }
//
//    override fun onCreateView(
//        inflater: LayoutInflater, container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View? {
//        // Inflate the layout for this fragment
//        binding = FragmentCartBinding.inflate(inflater, container, false)
//        auth = FirebaseAuth.getInstance()
//        retrieveCartItems()
//
//        binding.proceedbutton.setOnClickListener {
//            // Get order items details before proceeding to check out
//            getOrderItemsDetail()
//
//        }
//
//        return binding.root
//    }
//
//    private fun getOrderItemsDetail() {
//        val orderReference: DatabaseReference =
//            database.reference.child("user").child(userId).child("CartItem")
//
//        val foodName = mutableListOf<String>()
//        val foodPrice = mutableListOf<String>()
//        val foodImage = mutableListOf<String>()
//        val foodDescription = mutableListOf<String>()
//        val foodIngredient = mutableListOf<String>()
//        // get updated items quantity
//        val foodQuantities = adapter.getUpdatedQuantities()
//
//        orderReference.addListenerForSingleValueEvent(object : ValueEventListener {
//            override fun onDataChange(snapshot: DataSnapshot) {
//                for (foodSnapshot in snapshot.children) {
//                    // Get the cartItems to respective list
//                    val orderItems = foodSnapshot.getValue(CartItem::class.java)
//                    // add items details in to list
//                    orderItems?.foodName?.let { foodName.add(it) }
//                    orderItems?.foodPrice?.let { foodPrice.add(it) }
//                    orderItems?.foodImage?.let { foodImage.add(it) }
//                    orderItems?.foodDescription?.let { foodDescription.add(it) }
//                    orderItems?.foodIngredient?.let { foodIngredient.add(it) }
//                }
//                orderNow(
//                    foodName,
//                    foodPrice,
//                    foodImage,
//                    foodDescription,
//                    foodIngredient,
//                    foodQuantities
//                )
//            }
//
//            override fun onCancelled(error: DatabaseError) {
//                Toast.makeText(context, "Order Making Failed. Try Again", Toast.LENGTH_SHORT).show()
//            }
//
//        })
//    }
//
//    private fun orderNow(
//        foodName: MutableList<String>,
//        foodPrice: MutableList<String>,
//        foodImage: MutableList<String>,
//        foodDescription: MutableList<String>,
//        foodIngredient: MutableList<String>,
//        foodQuantities: MutableList<Int>
//    ) {
//        if (isAdded && context != null) {
//            val intent = Intent(requireContext(), PayoutActivity::class.java)
//            intent.putExtra("FoodItemName", foodName as ArrayList<String>)
//            intent.putExtra("FoodItemPrice", foodPrice as ArrayList<String>)
//            intent.putExtra("FoodItemImage", foodImage as ArrayList<String>)
//            intent.putExtra("FoodItemDescription", foodDescription as ArrayList<String>)
//            intent.putExtra("FoodItemIngredient", foodIngredient as ArrayList<String>)
//            intent.putExtra("FoodItemQuantity", foodQuantities as ArrayList<Int>)
//            startActivity(intent)
//        }
//    }
//
//    private fun retrieveCartItems() {
//        database = FirebaseDatabase.getInstance()
//        userId = auth.currentUser?.uid ?: ""
//        val foodReference: DatabaseReference =
//            database.reference.child("user").child(userId).child("CartItem")
//        // list to store cart items
//
//        // Initialize lists
//        foodNames = mutableListOf()
//        foodPrices = mutableListOf()
//        foodDescriptions = mutableListOf()
//        foodImageUri = mutableListOf()
//        foodIngredients = mutableListOf()
//        quantity = mutableListOf()
//
//        // fetch cart items from firebase
//        foodReference.addListenerForSingleValueEvent(object : ValueEventListener {
//            override fun onDataChange(snapshot: DataSnapshot) {
//                for (foodSnapshot in snapshot.children) {
//                    val cartItems = foodSnapshot.getValue(CartItem::class.java)
//
//                    // Add cart items to the respective lists
//                    cartItems?.foodName?.let { foodNames.add(it) }
//                    cartItems?.foodPrice?.let { foodPrices.add(it) }
//                    cartItems?.foodDescription?.let { foodDescriptions.add(it) }
//                    cartItems?.foodImage?.let { foodImageUri.add(it) }
//                    cartItems?.foodQuantity?.let { quantity.add(it) }
//                    cartItems?.foodIngredient?.let { foodIngredients.add(it) }
//                }
//                setAdapter()
//            }
//
//            private fun setAdapter() {
//                adapter = CartAdapter(
//                    requireContext(),
//                    foodNames,
//                    foodPrices,
//                    foodDescriptions,
//                    foodImageUri,
//                    quantity,
//                    foodIngredients
//                )
//                binding.cardrecyclerview.layoutManager =
//                    LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
//                binding.cardrecyclerview.adapter = adapter
//            }
//
//            override fun onCancelled(error: DatabaseError) {
//                Toast.makeText(context, "Data Not Retrieved", Toast.LENGTH_SHORT).show()
//            }
//
//        })
//    }
//}
//<----------------------------------------->
package com.example.food_order.Fragment

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.food_order.Adapter.CartAdapter
import com.example.food_order.PayoutActivity
import com.example.food_order.databinding.FragmentCartBinding
import com.example.food_order.model.CartItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class CartFragment : Fragment() {
    private lateinit var binding: FragmentCartBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var foodNames: MutableList<String>
    private lateinit var foodPrices: MutableList<String>
    private lateinit var foodDescriptions: MutableList<String>
    private lateinit var foodImageUri: MutableList<String>
    private lateinit var foodIngredients: MutableList<String>
    private lateinit var quantity: MutableList<Int>
    private lateinit var userId: String
    private lateinit var adapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCartBinding.inflate(inflater, container, false)
        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        userId = auth.currentUser?.uid ?: ""

        foodNames = mutableListOf()
        foodPrices = mutableListOf()
        foodDescriptions = mutableListOf()
        foodImageUri = mutableListOf()
        foodIngredients = mutableListOf()
        quantity = mutableListOf()

        retrieveCartItems()

        binding.proceedbutton.setOnClickListener {
            if (::adapter.isInitialized) {
                val updatedQuantities = adapter.getUpdatedQuantities()
                saveCartToTempOrders(updatedQuantities)
            } else {
                Toast.makeText(context, "Cart is empty", Toast.LENGTH_SHORT).show()
            }
        }

        return binding.root
    }

    private fun retrieveCartItems() {
        val foodReference: DatabaseReference =
            database.reference.child("user").child(userId).child("CartItem")

        foodReference.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                foodNames.clear()
                foodPrices.clear()
                foodDescriptions.clear()
                foodImageUri.clear()
                foodIngredients.clear()
                quantity.clear()

                for (foodSnapshot in snapshot.children) {
                    val cartItem = foodSnapshot.getValue(CartItem::class.java)
                    cartItem?.let {
                        foodNames.add(it.foodName ?: "")
                        foodPrices.add(it.foodPrice ?: "")
                        foodDescriptions.add(it.foodDescription ?: "")
                        foodImageUri.add(it.foodImage ?: "")
                        quantity.add(it.foodQuantity ?: 1)
                        foodIngredients.add(it.foodIngredient ?: "")
                    }
                }
                setupAdapter()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Data Not Retrieved", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupAdapter() {
        adapter = CartAdapter(
            requireContext(),
            foodNames,
            foodPrices,
            foodDescriptions,
            foodImageUri,
            quantity,
            foodIngredients
        )
        binding.cardrecyclerview.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.cardrecyclerview.adapter = adapter
    }

    /**
     * Save cart to a temporary node in Firebase to avoid sending large payload via Intent
     */
    private fun saveCartToTempOrders(updatedQuantities: MutableList<Int>) {
        val cartItems = mutableListOf<CartItem>()
        for (i in foodNames.indices) {
            val item = CartItem(
                foodName = foodNames[i],
                foodPrice = foodPrices[i],
                foodDescription = foodDescriptions[i],
                foodImage = foodImageUri[i],
                foodIngredient = foodIngredients[i],
                foodQuantity = updatedQuantities[i]
            )
            cartItems.add(item)
        }

        val tempOrderRef = FirebaseDatabase.getInstance().reference
            .child("tempOrders")
            .child(userId)

        tempOrderRef.setValue(cartItems)
            .addOnSuccessListener {
                // Pass only small key to PayoutActivity
                val intent = Intent(requireContext(), PayoutActivity::class.java)
                intent.putExtra("tempOrderKey", userId)
                startActivity(intent)
            }
            .addOnFailureListener {
                Toast.makeText(context, "Failed to prepare order", Toast.LENGTH_SHORT).show()
            }
    }
}
