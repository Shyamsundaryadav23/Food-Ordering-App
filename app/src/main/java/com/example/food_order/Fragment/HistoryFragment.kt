package com.example.food_order.Fragment


import android.content.Intent
import android.graphics.Color
import android.os.Bundle

import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.food_order.Adapter.BuyAgainAdapter
import com.example.food_order.databinding.FragmentHistoryBinding
import com.example.food_order.model.OrderDetails
import com.example.food_order.RecentOrderItemActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlin.jvm.java


class HistoryFragment : Fragment() {

    private lateinit var binding: FragmentHistoryBinding
    private lateinit var buyAgainAdapter: BuyAgainAdapter
    private lateinit var database: FirebaseDatabase
    private lateinit var auth: FirebaseAuth
    private lateinit var userId: String
    private var listOfOrderItem: MutableList<OrderDetails> = mutableListOf()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHistoryBinding.inflate(layoutInflater, container, false)


        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()

        // Retrieve and display the User Order history
        retrieveBuyHistory()

        binding.recentBuyItem.setOnClickListener{
            seeItemsRecentBuy()
        }
        binding.receiveButton.setOnClickListener {
            updateOrderStatus()
        }
        return binding.root
    }

    private fun updateOrderStatus() {
        val itemPushKey = listOfOrderItem[0].itemPushKey
        val completeOrderReference = database.reference.child("CompletedOrder").child(itemPushKey!!)
        completeOrderReference.child("paymentReceived").setValue(true)
    }

    private fun seeItemsRecentBuy() {
       listOfOrderItem.firstOrNull()?.let { recentBuy ->
          val intent = Intent(requireContext(), RecentOrderItemActivity::class.java)
           intent.putExtra("RecentBuyOrderItem", recentBuy)
           startActivity(intent)
       }
    }

    private fun retrieveBuyHistory() {
        binding.recentBuyItem.visibility = View.INVISIBLE
        userId = auth.currentUser?.uid ?: ""
        val buyItemRef = database.reference.child("user").child(userId).child("OrderHistory")
        val shortingQuery = buyItemRef.orderByChild("currentTime")
        shortingQuery.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (buySnapShot in snapshot.children) {
                    val buyHistoryItem = buySnapShot.getValue(OrderDetails::class.java)
                    buyHistoryItem?.let {
                        listOfOrderItem.add(it)
                    }
                }
                listOfOrderItem.reverse()
                if (listOfOrderItem.isNotEmpty()) {
                    setDataInRecentBuyItem()
                    setPreviousBuyItemRecyclerView()
                }
            }

            private fun setDataInRecentBuyItem() {
                binding.recentBuyItem.visibility = View.VISIBLE
                val recentOrderItem = listOfOrderItem.firstOrNull()
                recentOrderItem?.let { item ->
                    with(binding) {
                        buyAgainFoodName.text = item.foodNames?.firstOrNull() ?: ""
                        buyAgainFoodPrice.text = item.foodPrices?.firstOrNull() ?: ""

                        val imageBase64 = item.foodImages?.firstOrNull() ?: ""

                        try {
                            // Decode Base64 string to byte[]
                            val imageBytes =
                                android.util.Base64.decode(imageBase64, android.util.Base64.DEFAULT)

                            // Load with Glide directly from byte[]
                            Glide.with(requireContext())
                                .asBitmap()
                                .load(imageBytes)
                                .placeholder(android.R.color.darker_gray) // fallback
                                .into(buyAgainFoodImage)

                        } catch (e: Exception) {
                            e.printStackTrace()
                            buyAgainFoodImage.setImageResource(android.R.color.darker_gray) // fallback if decoding fails
                        }
                        listOfOrderItem.reverse()
                        val isOrderIsAccepted = listOfOrderItem[0].orderAccepted
                        if (isOrderIsAccepted == true) {
                            orderStatusView.background.setTint(Color.GREEN)
                            receiveButton.visibility = View.VISIBLE
                        }
                    }
                }
            }

            private fun setPreviousBuyItemRecyclerView() {
                val buyAgainFoodName = mutableListOf<String>()
                val buyAgainFoodPrice = mutableListOf<String>()
                val buyAgainFoodImage = mutableListOf<String>()
                for (i in 1 until listOfOrderItem.size) {
                    listOfOrderItem[i].foodNames?.firstOrNull()?.let { buyAgainFoodName.add(it) }
                    listOfOrderItem[i].foodPrices?.firstOrNull()?.let { buyAgainFoodPrice.add(it) }
                    listOfOrderItem[i].foodImages?.firstOrNull()?.let { buyAgainFoodImage.add(it) }
                }
                val rv = binding.BuyAgainRecyclerView
                rv.layoutManager = LinearLayoutManager(requireContext())
                buyAgainAdapter = BuyAgainAdapter(buyAgainFoodName, buyAgainFoodPrice, buyAgainFoodImage,requireContext())
                rv.adapter = buyAgainAdapter


            }


            override fun onCancelled(error: DatabaseError) {
                TODO("Not yet implemented")
            }


        })
    }
}