package com.example.food_order

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.food_order.databinding.ActivitySignupBinding
import com.example.food_order.model.UserModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.database
import kotlin.jvm.java

// private val Unit.default_web_client_id: Int

class SignupActivity : AppCompatActivity() {
    private lateinit var email: String
    private lateinit var password: String
    private lateinit var username: String
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    // private lateinit var googleSignInClient: GoogleSignInClient
    private val binding: ActivitySignupBinding by lazy {
        ActivitySignupBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

       // val googleSignInOptions = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestIdToken(getString(R.string.default_web_client_id)).requestEmail().build()
        // Initialize Firebase Auth
        auth = Firebase.auth

        // Initialize Firebase Database
        database = Firebase.database.reference

        // Google Sign-In Client
      //  googleSignInClient = GoogleSignIn.getClient(this, GoogleSignInOptions.DEFAULT_SIGN_IN)

        binding.createaccountbtn.setOnClickListener {
            username = binding.editTextText.text.toString()
            email = binding.editTextTextEmailAddress2.text.toString().trim()
            password = binding.editTextTextPassword2.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty() && username.isNotEmpty()) {
                createAccount(email, password)
            } else {
                Toast.makeText(this, "Please Enter All Fields", Toast.LENGTH_SHORT).show()
            }
        }


        binding.alreadyaccount.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

    }

//    private fun createAccount(email: String, password: String) {
//        auth.createUserWithEmailAndPassword(email, password)
//            .addOnCompleteListener(this) { task ->
//                if (task.isSuccessful) {
//                    // Sign in success, update UI with the signed-in user's information
//                    Toast.makeText(this, "Account Created Successfully", Toast.LENGTH_SHORT).show()
//                    saveUserData()
//                    val intent = Intent(this, LoginActivity::class.java)
//                    startActivity(intent)
//                } else {
//                    Toast.makeText(this, "Account Creation Failed", Toast.LENGTH_SHORT).show()
//                    Log.d("TAG", "createAccount: ${task.exception}")
//
//                }
//            }
//    }

//    private fun saveUserData() {
//        // Retrieve user data from UI elements
//        username = binding.editTextText.text.toString()
//        email = binding.editTextTextEmailAddress2.text.toString().trim()
//        password = binding.editTextTextPassword2.text.toString().trim()
//
//        // Create a user object
//        val user = UserModel(username, email, password)
//
//        // Save user data to Firebase Realtime Database
//        database.child("user").child(auth.currentUser!!.uid).setValue(user)
//
//
//    }
private fun createAccount(email: String, password: String) {
    auth.createUserWithEmailAndPassword(email, password)
        .addOnCompleteListener(this) { task ->
            if (task.isSuccessful) {
                Toast.makeText(this, "Account Created Successfully", Toast.LENGTH_SHORT).show()
                saveUserData()
                // After signup, go to MainActivity instead of Login
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(
                    this,
                    "Signup Failed: ${task.exception?.message}",
                    Toast.LENGTH_LONG
                ).show()
                Log.e("SignupError", "createAccount: ${task.exception}")
            }
        }
}

private fun saveUserData() {
    val userId = auth.currentUser?.uid ?: return
    username = binding.editTextText.text.toString().trim()
    email = binding.editTextTextEmailAddress2.text.toString().trim()
    password = binding.editTextTextPassword2.text.toString().trim()
    val user = UserModel(username, email, password)
    database.child("user").child(userId).setValue(user)
        .addOnSuccessListener {
            Log.d("DB", "User data saved")
        }
        .addOnFailureListener { e ->
            Log.e("DB", "Failed to save user data: ${e.message}")
        }
}

}

// class GoogleSignInClient {

// }
