package com.example.food_order.Adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.net.toUri
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.food_order.databinding.BuyAgainBinding

class BuyAgainAdapter(
    private val buyAgainFoodName: MutableList<String>,
    private val buyAgainFoodPrice: MutableList<String>,
    private val buyAgainFoodImage: MutableList<String>,
    private var requireContext: Context
) : RecyclerView.Adapter<BuyAgainAdapter.BuyagainViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BuyagainViewHolder {
        val binding = BuyAgainBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BuyagainViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: BuyagainViewHolder,
        position: Int
    ) {
        holder.bind(
            buyAgainFoodName[position],
            buyAgainFoodPrice[position],
            buyAgainFoodImage[position]
        )
    }

    override fun getItemCount(): Int = buyAgainFoodName.size

   inner class BuyagainViewHolder(private val binding: BuyAgainBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(FoodName: String, FoodPrice: String, FoodImage: String) {
            binding.buyAgainFoodName.text = FoodName
            binding.buyAgainFoodPrice.text = FoodPrice
            val uriString = FoodImage
            val uri = uriString.toUri()
            Glide.with(requireContext).load(uri).into(binding.buyAgainFoodImage)
        }

    }
}