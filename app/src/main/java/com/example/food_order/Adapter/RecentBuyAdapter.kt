package com.example.food_order.Adapter

import android.view.LayoutInflater
import android.content.Context
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.food_order.databinding.RecentBuyItemBinding
import androidx.core.net.toUri
import com.bumptech.glide.Glide

class RecentBuyAdapter(
    private var context: Context,
    private var foodNameList: ArrayList<String>,
    private var foodImageList: ArrayList<String>,
    private var foodPriceList: ArrayList<String>,
    private var foodQuantityList: ArrayList<Int>
) : RecyclerView.Adapter<RecentBuyAdapter.RecentViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecentViewHolder {
        val binding =
            RecentBuyItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RecentViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: RecentViewHolder,
        position: Int
    ) {
        holder.bind(position)
    }

    override fun getItemCount(): Int = foodNameList.size

    inner class RecentViewHolder(private val binding: RecentBuyItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(position: Int) {
            binding.apply {
                foodName.text = foodNameList[position]
                foodPrice.text = foodPriceList[position]
                foodQuantity.text = foodQuantityList[position].toString()
                val base64String = foodImageList[position]
                val cleanBase64 = base64String.substringAfter(",")

                try {
                    // Decode Base64 string into byte array
                    val imageBytes = Base64.decode(cleanBase64, Base64.DEFAULT)

                    // Convert byte array into Bitmap
                    val decodedBitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

                    // Set the Bitmap to your ImageView
                    foodImage.setImageBitmap(decodedBitmap)

                } catch (e: Exception) {
                    e.printStackTrace()
                    // Optional: fallback placeholder if decoding fails
                   foodImage.setImageResource(android.R.color.darker_gray)
                }
            }
        }

    }
}