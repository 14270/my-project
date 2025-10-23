package com.example.myproject.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.myproject.model.Note
import com.example.myproject.repository.NotesRepository

class NoteEditorViewModel : ViewModel() {

    private val repository = NotesRepository()

    val noteLiveData: LiveData<Note?> = repository.noteLiveData

    private val _liveEditContent = MutableLiveData<String>()
    val liveEditContent: LiveData<String> get() = _liveEditContent

    fun loadNoteById(noteId: String) {
        repository.getNoteById(noteId)
    }

    fun observeLiveEdit(noteId: String) {
        repository.listenLiveEdit(noteId) { content ->
            _liveEditContent.postValue(content)
        }
    }

    fun sendLiveEdit(noteId: String, content: String) {
        repository.sendLiveEdit(noteId, content)
    }

    fun saveOrUpdateNote(noteId: String?, title: String, content: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val note = Note(
            id = noteId ?: "",
            title = title,
            content = content
        )

        if (noteId.isNullOrEmpty()) {
            repository.addNote(note, onSuccess, onError)
        } else {
            repository.updateNote(note, onSuccess, onError)
        }
    }
}
