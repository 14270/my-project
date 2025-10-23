package com.example.myproject.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.myproject.model.Note
import com.example.myproject.utils.RealtimeDatabaseHelper
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class NotesRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val notesCollection = firestore.collection("notes")

    // LiveData for list of notes
    private val _notesList = MutableLiveData<List<Note>>()
    val notesList: LiveData<List<Note>> get() = _notesList

    // LiveData for a single note
    private val _noteLiveData = MutableLiveData<Note?>()
    val noteLiveData: LiveData<Note?> get() = _noteLiveData

    /**
     * 🔹 Fetch all notes in descending order by timestamp
     */
    fun getNotes() {
        notesCollection.orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val notes = snapshot.toObjects(Note::class.java)
                    _notesList.value = notes
                }
            }
    }

    /**
     * 🔹 Get a single note by ID
     */
    fun getNoteById(noteId: String) {
        notesCollection.document(noteId).get()
            .addOnSuccessListener { document ->
                val note = document.toObject(Note::class.java)
                _noteLiveData.postValue(note)
            }
            .addOnFailureListener {
                _noteLiveData.postValue(null)
            }
    }

    /**
     * 🔹 Add a new note
     */
    fun addNote(note: Note, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val doc = notesCollection.document()
        note.id = doc.id
        doc.set(note)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onFailure(e) }
    }

    /**
     * 🔹 Update an existing note
     */
    fun updateNote(note: Note, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        notesCollection.document(note.id).set(note)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onFailure(e) }
    }

    /**
     * 🔹 Delete a note
     */
    // FIX: Changed the parameter type from 'Note' to 'String'
    fun deleteNote(noteId: String, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        notesCollection.document(noteId).delete()
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e -> onFailure(e) }
    }

    /**
     * 🔹 Real-time editing sync via Realtime Database
     */
    fun sendLiveEdit(noteId: String, content: String) {
        RealtimeDatabaseHelper.sendLiveEdit(noteId, content)
    }

    fun listenLiveEdit(noteId: String, onUpdate: (String) -> Unit) {
        RealtimeDatabaseHelper.listenLiveEdit(noteId, onUpdate)
    }
}
