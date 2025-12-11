package com.example.food_order.Adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.food_order.Adapter.PopularAdapter.*
import com.example.food_order.DetailsActivity
import com.example.food_order.databinding.PopularitemBinding

class PopularAdapter ( private val items: List<String>,private val image: List<Int>,private val price: List<String>,private val requireContext: Context): RecyclerView.Adapter<PopularViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PopularViewHolder {
      return PopularViewHolder(PopularitemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(
        holder: PopularViewHolder,
        position: Int
    ) {
        val item = items[position]
        val images = image[position]
        val prices = price[position]
        holder.bind(item,images,prices)
        holder.itemView.setOnClickListener {
            // Setonclick listerner
            val intent = Intent(requireContext, DetailsActivity::class.java)
            intent.putExtra("MenuItemsName", item)
            intent.putExtra("MenuImage", images)
            requireContext.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    class PopularViewHolder (private val binding: PopularitemBinding) : RecyclerView.ViewHolder(binding.root) {
        private val imageview = binding.imageView5
        fun bind(item: String, images: Int, prices: String) {
            binding.foodnamepopular.text = item
            binding.pricepopular.text=prices
            imageview.setImageResource(images)

        }

    }
}


