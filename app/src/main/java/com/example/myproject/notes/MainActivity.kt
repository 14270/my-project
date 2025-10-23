package com.example.myproject.notes

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.myproject.R
import com.example.myproject.auth.LoginActivity
import com.example.myproject.utils.RealtimeDatabaseHelper
import com.example.myproject.viewmodel.NotesViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import de.hdodenhof.circleimageview.CircleImageView

class MainActivity : AppCompatActivity() {

    private lateinit var rvNotes: RecyclerView
    private lateinit var btnAddNote: FloatingActionButton
    private lateinit var ivProfile: CircleImageView
    private lateinit var adapter: NotesAdapter
    private val viewModel: NotesViewModel by viewModels()

    private val userId get() = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
    private val user get() = FirebaseAuth.getInstance().currentUser

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔹 Check if user is logged in
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            // User not logged in → go to LoginActivity
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // 🔹 User is logged in → proceed to MainActivity
        setContentView(R.layout.activity_main)

        // Initialize views
        rvNotes = findViewById(R.id.rvNotes)
        btnAddNote = findViewById(R.id.btnAddNote)
        ivProfile = findViewById(R.id.ivProfile)

        // Set up RecyclerView
        adapter = NotesAdapter(
            notes = emptyList(),
            onNoteClick = { note ->
                val intent = Intent(this, NoteEditorActivity::class.java)
                intent.putExtra("noteId", note.id)
                startActivity(intent)
            },
            onDeleteClick = { note ->
                viewModel.deleteNote(
                    note,
                    onSuccess = {
                        Toast.makeText(this, "Note deleted", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { e ->
                        Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        )

        rvNotes.layoutManager = LinearLayoutManager(this)
        rvNotes.adapter = adapter

        // Add note button
        btnAddNote.setOnClickListener {
            startActivity(Intent(this, NoteEditorActivity::class.java))
        }

        // Update user online status in Realtime Database
        RealtimeDatabaseHelper.setUserOnline(userId)

        // Observe LiveData from ViewModel
        viewModel.notesList.observe(this) { notes ->
            adapter.updateList(notes)
        }

        viewModel.loadNotes()

        // Load profile info
        loadUserProfile()
    }

    private fun loadUserProfile() {
        user?.photoUrl?.let { uri ->
            Glide.with(this)
                .load(uri)
                .placeholder(R.drawable.ic_profile)
                .into(ivProfile)
        }

        // Navigate to ProfileActivity when profile icon clicked
        ivProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }
    }
}
