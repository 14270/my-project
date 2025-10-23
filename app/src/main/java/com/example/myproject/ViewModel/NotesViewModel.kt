package com.example.myproject.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.example.myproject.model.Note
import com.example.myproject.repository.NotesRepository

class NotesViewModel : ViewModel() {

    private val repository = NotesRepository()

    // LiveData for list of notes
    val notesList: LiveData<List<Note>> = repository.notesList

    // Fetch notes from Firestore
    fun loadNotes() {
        repository.getNotes()
    }

    // Add a new note
    fun addNote(note: Note, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        repository.addNote(note, onSuccess, onFailure)
    }

    // Update an existing note
    fun updateNote(note: Note, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        repository.updateNote(note, onSuccess, onFailure)
    }

    // Delete a note (pass note.id as String)
    fun deleteNote(note: Note, onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        repository.deleteNote(note.id, onSuccess, onFailure)
    }
}
