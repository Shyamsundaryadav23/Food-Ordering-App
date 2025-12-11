package com.example.food_order.Adapter


import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.food_order.DetailsActivity
import com.example.food_order.databinding.MenuitemBinding
import com.example.food_order.model.MenuItem
import androidx.core.net.toUri
import android.util.Base64


class MenuAdapter(
    private val menuItems: List<MenuItem>,
    private val requireContext: Context,
): RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): MenuViewHolder {
        val binding= MenuitemBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return MenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder:MenuViewHolder, position: Int) {
        holder.bind(position)
    }

    override fun getItemCount(): Int {
        return menuItems.size
    }
    inner class MenuViewHolder(private val binding: MenuitemBinding): RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener {
                val position: Int = adapterPosition
                if(position != RecyclerView.NO_POSITION)
                {
                    openDetailActivity(position)
                }
            }
        }

        private fun openDetailActivity(position: Int) {
            val menuItem = menuItems[position]
            val intent = Intent(requireContext, DetailsActivity::class.java).apply {
               putExtra("MenuItemName", menuItem.foodName)
                putExtra("MenuItemPrice", menuItem.foodPrice)
                putExtra("MenuItemImage", menuItem.foodImage)
                putExtra("MenuItemDescription", menuItem.foodDescription)
                putExtra("MenuItemIngredients", menuItem.foodIngredient)
            }
            requireContext.startActivity(intent)
        }

        // set data in to recycler view items name,price,image
        fun bind(position: Int) {
            val menuItem = menuItems[position]
            binding.apply {
                menufoodnamepopular.text=menuItem.foodName
                menupricepopular.text=menuItem.foodPrice
                // Decode Base64 string into Bitmap and set in ImageView
                val bitmap = decodeBase64ToBitmap(menuItem.foodImage)
                if (bitmap != null) {
                    menuimage.setImageBitmap(bitmap)
                } else {
                    menuimage.setImageResource(android.R.color.darker_gray) // fallback image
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
    }

}
