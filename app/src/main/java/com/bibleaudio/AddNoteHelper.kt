package com.bibleaudio

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import com.google.android.material.snackbar.Snackbar

object AddNoteHelper {

    fun showAddNoteDialog(
        context: Context,
        reference: BibleReference,
        verseNumber: Int = 0,
        onNoteSaved: () -> Unit
    ) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_note, null)

        val dialogTitle = dialogView.findViewById<TextView>(R.id.dialogTitle)
        val dialogReference = dialogView.findViewById<TextView>(R.id.dialogReference)
        val categorySpinner = dialogView.findViewById<Spinner>(R.id.categorySpinner)
        val noteTitle = dialogView.findViewById<EditText>(R.id.noteTitle)
        val noteContent = dialogView.findViewById<EditText>(R.id.noteContent)

        // Setup reference text
        val refText = if (verseNumber > 0) {
            "${reference.book.name} ${reference.chapterNumber}:$verseNumber"
        } else {
            "${reference.book.name} ${reference.chapterNumber}"
        }
        dialogReference.text = refText

        // Setup category spinner
        val categories = NoteCategory.values().map { "${it.emoji} ${it.displayName}" }
        val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter

        // Pre-select "Mystère" if available
        val mysteryIndex = NoteCategory.values().indexOf(NoteCategory.MYSTERE)
        if (mysteryIndex >= 0) {
            categorySpinner.setSelection(mysteryIndex)
        }

        val dialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .create()

        dialogView.findViewById<Button>(R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }

        dialogView.findViewById<Button>(R.id.btnSave).setOnClickListener {
            val title = noteTitle.text.toString().trim()
            val content = noteContent.text.toString().trim()

            if (title.isEmpty()) {
                noteTitle.error = "Le titre est requis"
                return@setOnClickListener
            }

            if (content.isEmpty()) {
                noteContent.error = "Le contenu est requis"
                return@setOnClickListener
            }

            val selectedCategory = NoteCategory.values()[categorySpinner.selectedItemPosition]

            val note = Note(
                bookAbbrev = reference.book.abbrev,
                bookName = reference.book.name,
                chapterNumber = reference.chapterNumber,
                verseNumber = verseNumber,
                title = title,
                content = content,
                category = selectedCategory
            )

            val db = NotesDatabase(context)
            val noteId = db.addNote(note)

            if (noteId > 0) {
                dialog.dismiss()
                onNoteSaved()

                // Show confirmation
                if (context is android.app.Activity) {
                    Snackbar.make(
                        context.findViewById(android.R.id.content),
                        "Note enregistrée ✓",
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
            }
        }

        dialog.show()
    }
}
