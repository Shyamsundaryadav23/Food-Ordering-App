package com.example.food_order.Adapter

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.food_order.databinding.CartItemBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class CartAdapter(
    private val context: Context,
    private val cartItems: MutableList<String>,
    private val cartItemPrices: MutableList<String>,
    private val cartDescriptions: MutableList<String>,
    private val cartImages: MutableList<String>,
    private val cartQuantity: MutableList<Int>,
    private val cartIngredients: MutableList<String>
) : RecyclerView.Adapter<CartAdapter.CardViewHolder>() {

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private val userId = auth.currentUser?.uid ?: ""
    private val cartItemsReference = database.reference.child("user").child(userId).child("CartItem")

    // Internal copy of quantities
    private var itemQuantities = cartQuantity.toIntArray()

    fun getUpdatedQuantities(): MutableList<Int> {
        return itemQuantities.toMutableList()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardViewHolder {
        val binding = CartItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CardViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int = cartItems.size

    inner class CardViewHolder(private val binding: CartItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(position: Int) {
            binding.apply {
                val quantity = itemQuantities[position]
                cartfoodname.text = cartItems[position]
                cartitemprice.text = cartItemPrices[position]

                // Decode Base64 image safely
                val base64String = cartImages[position]
                val bitmap = decodeBase64ToBitmap(base64String)
                if (bitmap != null) {
                    cartImage.setImageBitmap(bitmap)
                } else {
                    cartImage.setImageResource(android.R.drawable.ic_menu_report_image)
                }

                cartItemQuantity.text = quantity.toString()

                minusbtn.setOnClickListener { decreaseQuantity(position) }
                plusbtn.setOnClickListener { increaseQuantity(position) }

                deletebtn.setOnClickListener {
                    val itemPosition = bindingAdapterPosition
                    if (itemPosition != RecyclerView.NO_POSITION && itemPosition < cartItems.size) {
                        deleteItem(itemPosition)
                    }
                }
            }
        }
        fun decodeBase64ToBitmap(base64Str: String?): Bitmap? {
            return try {
                if (base64Str.isNullOrEmpty()) return null
                val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }


        private fun decreaseQuantity(position: Int) {
            if (itemQuantities[position] > 1) {
                itemQuantities[position]--
                cartQuantity[position] = itemQuantities[position]
                binding.cartItemQuantity.text = itemQuantities[position].toString()
            }
        }

        private fun increaseQuantity(position: Int) {
            if (itemQuantities[position] < 10) {
                itemQuantities[position]++
                cartQuantity[position] = itemQuantities[position]
                binding.cartItemQuantity.text = itemQuantities[position].toString()
            }
        }

        private fun deleteItem(position: Int) {
            cartItemsReference.addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val key = snapshot.children.elementAtOrNull(position)?.key
                    if (key != null) {
                        cartItemsReference.child(key).removeValue().addOnSuccessListener {
                            removeItem(position)
                            Toast.makeText(context, "Item Deleted", Toast.LENGTH_SHORT).show()
                        }.addOnFailureListener {
                            Toast.makeText(context, "Failed to delete item", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Item not found in database", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        }

        private fun removeItem(position: Int) {
            cartItems.removeAt(position)
            cartImages.removeAt(position)
            cartDescriptions.removeAt(position)
            cartQuantity.removeAt(position)
            cartItemPrices.removeAt(position)
            cartIngredients.removeAt(position)
            itemQuantities = itemQuantities.filterIndexed { index, _ -> index != position }.toIntArray()
            notifyItemRemoved(position)
            notifyItemRangeChanged(position, cartItems.size)
        }

//        private fun getUniqueKeyAtPosition(positionRetrieve: Int, onCompletion: (String?) -> Unit) {
//            cartItemsReference.addListenerForSingleValueEvent(object : ValueEventListener {
//                override fun onDataChange(snapshot: DataSnapshot) {
//                    var uniqueKey: String? = null
//                    snapshot.children.forEachIndexed { index, dataSnapshot ->
//                        if (index == positionRetrieve) {
//                            uniqueKey = dataSnapshot.key
//                            return@forEachIndexed
//                        }
//                    }
//                    onCompletion(uniqueKey)
//                }
//
//                override fun onCancelled(error: DatabaseError) {}
//            })
//        }
    }
}
