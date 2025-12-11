package com.example.food_order


import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.food_order.databinding.ActivityDetailsBinding
import com.example.food_order.model.CartItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import android.util.Base64

class DetailsActivity : AppCompatActivity() {
    private lateinit var  binding: ActivityDetailsBinding
    private var foodName: String? = null
    private var foodImage: String? = null
    private var foodDescription: String? = null
    private var foodIngredient: String? = null
    private var foodPrice: String? = null
    private lateinit var auth : FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        binding= ActivityDetailsBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        auth = FirebaseAuth.getInstance()
        foodName  = intent.getStringExtra("MenuItemName")
        foodImage = intent.getStringExtra("MenuItemImage")
        foodDescription = intent.getStringExtra("MenuItemDescription")
        foodIngredient = intent.getStringExtra("MenuItemIngredients")
        foodPrice = intent.getStringExtra("MenuItemPrice")

        with(binding) {
            detailfoodname.text = foodName
            descriptiontextView.text = foodDescription
            ingredienttextview.text = foodIngredient

            // Convert Base64 string to Bitmap and show in ImageView
            if (!foodImage.isNullOrEmpty()) {
                try {
                    val decodedString = Base64.decode(foodImage, Base64.DEFAULT)
                    val decodedByte: Bitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                    detailimageview.setImageBitmap(decodedByte)
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@DetailsActivity, "Error loading image", Toast.LENGTH_SHORT).show()
                }
            }
        }



        binding.backimageViewbtn.setOnClickListener {
            finish()

        }
        binding.detailaddtocartbutton.setOnClickListener {
            addItemToCart()
        }

    }

    private fun addItemToCart() {
        val database  = FirebaseDatabase.getInstance().reference
        val userId = auth.currentUser?.uid?:""
        // Create a CartItem object
        val cartItem = CartItem(foodName.toString(),foodImage.toString(),foodDescription.toString(),foodPrice.toString(),1)
        // Save the cart item to the database

        database.child("user").child(userId).child("CartItem").push().setValue(cartItem).addOnSuccessListener {
            Toast.makeText(this,"Item added to cart successfully",Toast.LENGTH_SHORT).show()
        }.addOnFailureListener{
        Toast.makeText(this, "Item Not added to cart", Toast.LENGTH_SHORT).show()
    }
    }
}