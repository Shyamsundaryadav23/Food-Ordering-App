package com.example.food_order.Fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.denzcoskun.imageslider.constants.ScaleTypes
import com.denzcoskun.imageslider.interfaces.ItemClickListener
import com.denzcoskun.imageslider.models.SlideModel
import com.example.food_order.Adapter.MenuAdapter
import com.example.food_order.R
import com.example.food_order.databinding.FragmentHomeBinding
import com.example.food_order.model.MenuItem
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var database: FirebaseDatabase
    private lateinit var menuItems : MutableList<MenuItem>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        binding.viewAllmenu.setOnClickListener {
            val bottomSheetDialog = MenuBottomSheetFragment()
            bottomSheetDialog.show(parentFragmentManager,"Test")
        }
        // Retrieve and Display popular menu items
        retrieveAndDisplayMenuItems()
        return binding.root

    }

    private fun retrieveAndDisplayMenuItems() {
        database = FirebaseDatabase.getInstance()
        val menuRef: DatabaseReference = database.reference.child("Menu")
        menuItems = mutableListOf()

        // Retrieve data from Firebase
        menuRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                for (menuSnapshot in snapshot.children) {
                    val menuItem = menuSnapshot.getValue(MenuItem::class.java)
                    menuItem?.let {
                        menuItems.add(it)
                    }
                }
                // Display  a random popular menu item
                randomPopularItem()


        }

            override fun onCancelled(error: DatabaseError) {
                TODO("Not yet implemented")
            }


        })
    }
    private fun randomPopularItem() {
       // create as shuffle list of menu items
        val index = menuItems.indices.toList().shuffled()
        val numItemToShow = 5
        val subSetMenuItem = index.take(numItemToShow).map{menuItems[it]}
        setPopularItemAdapter(subSetMenuItem)
    }

    private fun setPopularItemAdapter(subSetMenuItem: List<MenuItem>) {
        val adapter = MenuAdapter(subSetMenuItem, requireContext())
        binding.popularrecyclerview.layoutManager = LinearLayoutManager(requireContext())
        binding.popularrecyclerview.adapter = adapter
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val imageList = ArrayList<SlideModel>()
        imageList.add(SlideModel(R.drawable.banner1, ScaleTypes.FIT))
        imageList.add(SlideModel(R.drawable.banner2, ScaleTypes.FIT))
        imageList.add(SlideModel(R.drawable.banner3, ScaleTypes.FIT))
        val imageSlider = binding.imageSlider
        imageSlider.setImageList(imageList)
        imageSlider.setImageList(imageList, ScaleTypes.FIT)
        imageSlider.setItemClickListener(object : ItemClickListener {
            override fun doubleClick(position: Int) {
                TODO("Not yet implemented")
            }

            override fun onItemSelected(position: Int) {
                val itemMessage = "Selected Image $position"
                android.widget.Toast.makeText(requireContext(), itemMessage, android.widget.Toast.LENGTH_SHORT).show()
            }
        })
    }
}