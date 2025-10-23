package com.example.myproject.notes

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myproject.R
import com.example.myproject.model.Note
import com.example.myproject.utils.RealtimeDatabaseHelper
import com.example.myproject.utils.FirestoreHelper

class NoteEditorActivity : AppCompatActivity() {

    private lateinit var editTextTitle: EditText
    private lateinit var editTextNote: EditText
    private lateinit var btnSaveNote: Button
    private lateinit var btnBack: ImageButton
    private var noteId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_note_editor)

        // ✅ Match XML IDs
        editTextTitle = findViewById(R.id.editTextTitle)
        editTextNote = findViewById(R.id.editTextNote)
        btnSaveNote = findViewById(R.id.btnSaveNote)
        btnBack = findViewById(R.id.btnBack)

        // Back button
        btnBack.setOnClickListener { finish() }

        noteId = intent.getStringExtra("noteId")

        // Load existing note if editing
        if (!noteId.isNullOrEmpty()) {
            FirestoreHelper.getNotes { notes ->
                val note = notes.find { it.id == noteId }
                note?.let {
                    editTextTitle.setText(it.title)
                    editTextNote.setText(it.content)
                }
            }

            // Listen for live edits
            RealtimeDatabaseHelper.listenLiveEdit(noteId!!) { content ->
                if (editTextNote.text.toString() != content) {
                    editTextNote.setText(content)
                }
            }
        }

        // Detect text changes for live editing
        editTextNote.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                noteId?.let { RealtimeDatabaseHelper.sendLiveEdit(it, s.toString()) }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Save button logic
        btnSaveNote.setOnClickListener {
            val title = editTextTitle.text.toString()
            val content = editTextNote.text.toString()

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val note = Note(
                id = noteId ?: "",
                title = title,
                content = content
            )

            if (noteId.isNullOrEmpty()) {
                // Add new note
                FirestoreHelper.addNote(note, {
                    Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
                    finish()
                }, { e ->
                    Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
                })
            } else {
                // Update existing note
                FirestoreHelper.updateNote(note, {
                    Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show()
                    finish()
                }, { e ->
                    Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
                })
            }
        }
    }
}
