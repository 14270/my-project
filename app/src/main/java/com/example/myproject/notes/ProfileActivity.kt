package com.example.myproject.notes

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.myproject.R
import com.example.myproject.auth.LoginActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import de.hdodenhof.circleimageview.CircleImageView

class ProfileActivity : AppCompatActivity() {

    private val user = FirebaseAuth.getInstance().currentUser
    private lateinit var googleSignInClient: GoogleSignInClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Configure Google Sign-In
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        val ivAvatar = findViewById<CircleImageView>(R.id.ivAvatar)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        val tvGreeting = findViewById<TextView>(R.id.tvGreeting)
        val ivClose = findViewById<ImageView>(R.id.ivClose)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val tvPrivacy = findViewById<TextView>(R.id.tvPrivacy)
        val tvTerms = findViewById<TextView>(R.id.tvTerms)

        // Load user info
        user?.let {
            Glide.with(this)
                .load(it.photoUrl)
                .placeholder(R.drawable.ic_profile)
                .into(ivAvatar)

            tvEmail.text = it.email ?: "No Email"
            tvGreeting.text = "Hi, ${it.displayName ?: "User"}!"
        }

        // Close activity
        ivClose.setOnClickListener { finish() }

        // Logout button
        btnLogout.setOnClickListener {
            showLogoutConfirmationDialog()
        }

        // Policy click handlers
        tvPrivacy.setOnClickListener {
            Toast.makeText(this, "Privacy Policy clicked", Toast.LENGTH_SHORT).show()
        }

        tvTerms.setOnClickListener {
            Toast.makeText(this, "Terms of Service clicked", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performLogout() {
        // Sign out from Firebase
        FirebaseAuth.getInstance().signOut()

        // Sign out from Google
        googleSignInClient.signOut().addOnCompleteListener(this) {
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            
            // Navigate to LoginActivity and clear the back stack
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}
