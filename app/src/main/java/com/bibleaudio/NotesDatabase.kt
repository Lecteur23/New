package com.bibleaudio

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class NotesDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "bible_notes.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_NOTES = "notes"
        private const val COLUMN_ID = "id"
        private const val COLUMN_BOOK_ABBREV = "book_abbrev"
        private const val COLUMN_BOOK_NAME = "book_name"
        private const val COLUMN_CHAPTER = "chapter_number"
        private const val COLUMN_VERSE = "verse_number"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_CONTENT = "content"
        private const val COLUMN_CATEGORY = "category"
        private const val COLUMN_TIMESTAMP = "timestamp"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NOTES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_BOOK_ABBREV TEXT NOT NULL,
                $COLUMN_BOOK_NAME TEXT NOT NULL,
                $COLUMN_CHAPTER INTEGER NOT NULL,
                $COLUMN_VERSE INTEGER DEFAULT 0,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_CONTENT TEXT NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_TIMESTAMP INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(createTable)

        // Index pour recherche rapide
        db.execSQL("CREATE INDEX idx_book_chapter ON $TABLE_NOTES($COLUMN_BOOK_ABBREV, $COLUMN_CHAPTER)")
        db.execSQL("CREATE INDEX idx_timestamp ON $TABLE_NOTES($COLUMN_TIMESTAMP DESC)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTES")
        onCreate(db)
    }

    fun addNote(note: Note): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_BOOK_ABBREV, note.bookAbbrev)
            put(COLUMN_BOOK_NAME, note.bookName)
            put(COLUMN_CHAPTER, note.chapterNumber)
            put(COLUMN_VERSE, note.verseNumber)
            put(COLUMN_TITLE, note.title)
            put(COLUMN_CONTENT, note.content)
            put(COLUMN_CATEGORY, note.category.name)
            put(COLUMN_TIMESTAMP, note.timestamp)
        }
        return db.insert(TABLE_NOTES, null, values)
    }

    fun updateNote(note: Note): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, note.title)
            put(COLUMN_CONTENT, note.content)
            put(COLUMN_CATEGORY, note.category.name)
        }
        return db.update(TABLE_NOTES, values, "$COLUMN_ID = ?", arrayOf(note.id.toString()))
    }

    fun deleteNote(noteId: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_NOTES, "$COLUMN_ID = ?", arrayOf(noteId.toString()))
    }

    fun getAllNotes(): List<Note> {
        val notes = mutableListOf<Note>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NOTES,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_TIMESTAMP DESC"
        )
        notes.addAll(cursorToNotes(cursor))
        cursor.close()
        return notes
    }

    fun getNotesByChapter(bookAbbrev: String, chapterNumber: Int): List<Note> {
        val notes = mutableListOf<Note>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NOTES,
            null,
            "$COLUMN_BOOK_ABBREV = ? AND $COLUMN_CHAPTER = ?",
            arrayOf(bookAbbrev, chapterNumber.toString()),
            null,
            null,
            "$COLUMN_VERSE ASC, $COLUMN_TIMESTAMP DESC"
        )
        notes.addAll(cursorToNotes(cursor))
        cursor.close()
        return notes
    }

    fun getNotesByCategory(category: NoteCategory): List<Note> {
        val notes = mutableListOf<Note>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NOTES,
            null,
            "$COLUMN_CATEGORY = ?",
            arrayOf(category.name),
            null,
            null,
            "$COLUMN_TIMESTAMP DESC"
        )
        notes.addAll(cursorToNotes(cursor))
        cursor.close()
        return notes
    }

    fun searchNotes(query: String): List<Note> {
        val notes = mutableListOf<Note>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NOTES,
            null,
            "$COLUMN_TITLE LIKE ? OR $COLUMN_CONTENT LIKE ?",
            arrayOf("%$query%", "%$query%"),
            null,
            null,
            "$COLUMN_TIMESTAMP DESC"
        )
        notes.addAll(cursorToNotes(cursor))
        cursor.close()
        return notes
    }

    fun getNotesCount(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_NOTES", null)
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()
        return count
    }

    private fun cursorToNotes(cursor: Cursor): List<Note> {
        val notes = mutableListOf<Note>()
        if (cursor.moveToFirst()) {
            do {
                notes.add(
                    Note(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        bookAbbrev = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_ABBREV)),
                        bookName = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BOOK_NAME)),
                        chapterNumber = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CHAPTER)),
                        verseNumber = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_VERSE)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                        content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CONTENT)),
                        category = NoteCategory.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY))),
                        timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TIMESTAMP))
                    )
                )
            } while (cursor.moveToNext())
        }
        return notes
    }
}
