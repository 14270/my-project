package com.example.myproject.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.myproject.notes.MainActivity
import com.example.myproject.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.SignInButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.FirebaseDatabase

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var btnGoogleSignIn: SignInButton
    private var progressBar: ProgressBar? = null

    companion object {
        private const val TAG = "LoginActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        // 🔹 If user already logged in, navigate to MainActivity
        auth.currentUser?.let {
            navigateToMainActivity()
            return
        }

        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn)
        progressBar = findViewById(R.id.progressBar)

        // 🔹 Configure Google Sign-In
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        // 🔹 Sign out from Google to ensure fresh login
        googleSignInClient.signOut()

        // 🔹 Register Activity Result launcher
        val googleSignInLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                if (account != null && account.idToken != null) {
                    Log.d(TAG, "Google Sign-In successful, authenticating with Firebase")
                    firebaseAuthWithGoogle(account.idToken!!)
                } else {
                    setLoading(false)
                    Toast.makeText(
                        this,
                        "Google Sign-In failed: Unable to get account information",
                        Toast.LENGTH_LONG
                    ).show()
                    Log.e(TAG, "Google account or ID token is null")
                }
            } catch (e: ApiException) {
                setLoading(false)
                val errorMessage = when (e.statusCode) {
                    7 -> "Network error. Please check your internet connection."
                    10 -> "Developer error. Please check your configuration."
                    12501 -> "Sign-In cancelled"
                    else -> "Google Sign-In failed: ${e.message}"
                }
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                Log.e(TAG, "Google Sign-In failed with status code: ${e.statusCode}", e)
            }
        }

        // 🔹 Google Sign-In button click
        btnGoogleSignIn.setOnClickListener {
            setLoading(true)
            val signInIntent = googleSignInClient.signInIntent
            googleSignInLauncher.launch(signInIntent)
        }

        // Set button size and style
        btnGoogleSignIn.setSize(SignInButton.SIZE_WIDE)
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        setLoading(true)
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    Log.d(TAG, "Firebase authentication successful")
                    val user = auth.currentUser

                    // 🔹 Save user info to Firebase Realtime Database
                    user?.let {
                        val database = FirebaseDatabase.getInstance().getReference("users")
                        val userData = mapOf(
                            "uid" to it.uid,
                            "name" to (it.displayName ?: ""),
                            "email" to (it.email ?: ""),
                            "photoUrl" to (it.photoUrl?.toString() ?: ""),
                            "lastLogin" to System.currentTimeMillis()
                        )
                        
                        database.child(it.uid).setValue(userData)
                            .addOnSuccessListener {
                                Log.d(TAG, "User data saved to database")
                                Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
                                navigateToMainActivity()
                            }
                            .addOnFailureListener { e ->
                                Log.e(TAG, "Failed to save user data", e)
                                // Still navigate even if database save fails
                                Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()
                                navigateToMainActivity()
                            }
                    } ?: run {
                        setLoading(false)
                        Toast.makeText(this, "Failed to get user information", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    setLoading(false)
                    val errorMessage = task.exception?.message ?: "Unknown error"
                    Toast.makeText(
                        this,
                        "Authentication Failed: $errorMessage",
                        Toast.LENGTH_LONG
                    ).show()
                    Log.e(TAG, "Firebase authentication failed", task.exception)
                }
            }
    }

    private fun navigateToMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun setLoading(isLoading: Boolean) {
        runOnUiThread {
            progressBar?.visibility = if (isLoading) View.VISIBLE else View.GONE
            btnGoogleSignIn.isEnabled = !isLoading
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        setLoading(false)
    }
}
