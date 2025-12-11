package com.example.food_order

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.food_order.databinding.ActivityLoginBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.database.FirebaseDatabase

class LoginActivity : AppCompatActivity() {
    private lateinit var email : String
    private lateinit var password : String
    private lateinit var auth : FirebaseAuth
    private lateinit var database: FirebaseDatabase
    //private lateinit var googleSignInClient: GoogleSignInClient
    private val binding : ActivityLoginBinding by lazy { ActivityLoginBinding.inflate(layoutInflater) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        // FirebaseApp.initializeApp(this)
        auth = Firebase.auth
        // Firebase initialization
        database = FirebaseDatabase.getInstance()

        binding.loginbutton.setOnClickListener {
            email = binding.editTextTextEmailAddress.text.toString().trim()
            password = binding.editTextTextPassword.text.toString().trim()

            if (email.isBlank() || password.isBlank())
            {
                Toast.makeText(this,"Please enter all the details", Toast.LENGTH_SHORT).show()
            }
            else
            {
                createUser()

            }
        }

        binding.donotaccount.setOnClickListener {
            val intent = Intent(this, SignupActivity::class.java)
            startActivity(intent)
        }

    }

    private fun createUser() {
       auth.signInWithEmailAndPassword(email,password).addOnCompleteListener { task ->
           if (task.isSuccessful)
           {
               val user = auth.currentUser
               Toast.makeText(this,"Login Successfully", Toast.LENGTH_SHORT).show()
               updateUI(user)
           }
           else
           {
               Toast.makeText(
                   this,
                   "Login Failed: ${task.exception?.message}",
                   Toast.LENGTH_LONG
               ).show()           }
       }
    }
   override fun onStart() {
       super.onStart()
       val currentUser = auth.currentUser
       updateUI(currentUser)
   }
    private fun updateUI(user: FirebaseUser?) {
        if (user != null)
        {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

    }
}