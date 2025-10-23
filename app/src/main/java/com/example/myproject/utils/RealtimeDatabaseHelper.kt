package com.example.myproject.utils

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

object RealtimeDatabaseHelper {
    private val db = FirebaseDatabase.getInstance()
    private val presenceRef = db.getReference("presence")
    private val liveEditRef = db.getReference("liveEdit")

    fun setUserOnline(userId: String) {
        presenceRef.child(userId).setValue(true)
        presenceRef.child(userId).onDisconnect().setValue(false)
    }

    fun sendLiveEdit(noteId: String, content: String) {
        liveEditRef.child(noteId).setValue(content)
    }

    fun listenLiveEdit(noteId: String, onUpdate: (String) -> Unit) {
        liveEditRef.child(noteId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val content = snapshot.getValue(String::class.java)
                if (content != null) onUpdate(content)
            }

            override fun onCancelled(error: DatabaseError) {
                // You can log or handle the error if needed
            }
        })
    }
}