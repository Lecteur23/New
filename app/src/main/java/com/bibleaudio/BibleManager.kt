package com.bibleaudio

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader

class BibleManager(private val context: Context) {

    private val books = mutableListOf<Book>()

    // Mapping des abbréviations aux noms complets et numéros de dossiers audio
    private val bookMetadata = mapOf(
        // Ancien Testament
        "gn" to Triple("Genèse", Testament.OLD, "1"),
        "ex" to Triple("Exode", Testament.OLD, "2"),
        "lv" to Triple("Lévitique", Testament.OLD, "3"),
        "nm" to Triple("Nombres", Testament.OLD, "4"),
        "dt" to Triple("Deutéronome", Testament.OLD, "5"),
        "js" to Triple("Josué", Testament.OLD, "6"),
        "jg" to Triple("Juges", Testament.OLD, "7"),
        "rt" to Triple("Ruth", Testament.OLD, "8"),
        "1sm" to Triple("1 Samuel", Testament.OLD, "9"),
        "2sm" to Triple("2 Samuel", Testament.OLD, "10"),
        "1rs" to Triple("1 Rois", Testament.OLD, "11"),
        "2rs" to Triple("2 Rois", Testament.OLD, "12"),
        "1ch" to Triple("1 Chroniques", Testament.OLD, "13"),
        "2ch" to Triple("2 Chroniques", Testament.OLD, "14"),
        "esd" to Triple("Esdras", Testament.OLD, "15"),
        "ne" to Triple("Néhémie", Testament.OLD, "16"),
        "est" to Triple("Esther", Testament.OLD, "17"),
        "jb" to Triple("Job", Testament.OLD, "18"),
        "ps" to Triple("Psaumes", Testament.OLD, "19"),
        "pv" to Triple("Proverbes", Testament.OLD, "20"),
        "ec" to Triple("Ecclésiaste", Testament.OLD, "21"),
        "ct" to Triple("Cantique", Testament.OLD, "22"),
        "is" to Triple("Ésaïe", Testament.OLD, "23"),
        "jr" to Triple("Jérémie", Testament.OLD, "24"),
        "lm" to Triple("Lamentations", Testament.OLD, "25"),
        "ez" to Triple("Ézéchiel", Testament.OLD, "26"),
        "dn" to Triple("Daniel", Testament.OLD, "27"),
        "os" to Triple("Osée", Testament.OLD, "28"),
        "jl" to Triple("Joël", Testament.OLD, "29"),
        "am" to Triple("Amos", Testament.OLD, "30"),
        "ob" to Triple("Abdias", Testament.OLD, "31"),
        "jn" to Triple("Jonas", Testament.OLD, "32"),
        "mq" to Triple("Michée", Testament.OLD, "33"),
        "na" to Triple("Nahum", Testament.OLD, "34"),
        "hc" to Triple("Habacuc", Testament.OLD, "35"),
        "sf" to Triple("Sophonie", Testament.OLD, "36"),
        "ag" to Triple("Aggée", Testament.OLD, "37"),
        "zc" to Triple("Zacharie", Testament.OLD, "38"),
        "ml" to Triple("Malachie", Testament.OLD, "39"),
        // Nouveau Testament
        "mt" to Triple("Matthieu", Testament.NEW, "40"),
        "mc" to Triple("Marc", Testament.NEW, "41"),
        "lc" to Triple("Luc", Testament.NEW, "42"),
        "jn" to Triple("Jean", Testament.NEW, "43"),
        "at" to Triple("Actes", Testament.NEW, "44"),
        "rm" to Triple("Romains", Testament.NEW, "45"),
        "1co" to Triple("1 Corinthiens", Testament.NEW, "46"),
        "2co" to Triple("2 Corinthiens", Testament.NEW, "47"),
        "gl" to Triple("Galates", Testament.NEW, "48"),
        "ep" to Triple("Éphésiens", Testament.NEW, "49"),
        "ph" to Triple("Philippiens", Testament.NEW, "50"),
        "cl" to Triple("Colossiens", Testament.NEW, "51"),
        "1th" to Triple("1 Thessaloniciens", Testament.NEW, "52"),
        "2th" to Triple("2 Thessaloniciens", Testament.NEW, "53"),
        "1tm" to Triple("1 Timothée", Testament.NEW, "54"),
        "2tm" to Triple("2 Timothée", Testament.NEW, "55"),
        "tt" to Triple("Tite", Testament.NEW, "56"),
        "phm" to Triple("Philémon", Testament.NEW, "57"),
        "hb" to Triple("Hébreux", Testament.NEW, "58"),
        "jc" to Triple("Jacques", Testament.NEW, "59"),
        "1pe" to Triple("1 Pierre", Testament.NEW, "60"),
        "2pe" to Triple("2 Pierre", Testament.NEW, "61"),
        "1jn" to Triple("1 Jean", Testament.NEW, "62"),
        "2jn" to Triple("2 Jean", Testament.NEW, "63"),
        "3jn" to Triple("3 Jean", Testament.NEW, "64"),
        "jd" to Triple("Jude", Testament.NEW, "65"),
        "ap" to Triple("Apocalypse", Testament.NEW, "66")
    )

    data class JsonBook(
        val abbrev: String,
        val chapters: List<List<String>>
    )

    fun loadBible() {
        val inputStream = context.assets.open("bible_fr.json")
        val reader = InputStreamReader(inputStream)
        val type = object : TypeToken<List<JsonBook>>() {}.type
        val jsonBooks: List<JsonBook> = Gson().fromJson(reader, type)
        reader.close()

        books.clear()
        var bookIndex = 0
        for (jsonBook in jsonBooks) {
            val metadata = bookMetadata[jsonBook.abbrev]
            if (metadata != null) {
                val (name, testament, audioFolder) = metadata
                books.add(
                    Book(
                        abbrev = jsonBook.abbrev,
                        name = name,
                        chapters = jsonBook.chapters,
                        testament = testament,
                        bookNumber = bookIndex++,
                        audioFolder = audioFolder
                    )
                )
            }
        }
    }

    fun getAllBooks(): List<Book> = books

    fun getBooksByTestament(testament: Testament): List<Book> {
        return books.filter { it.testament == testament }
    }

    fun getBook(abbrev: String): Book? {
        return books.find { it.abbrev == abbrev }
    }

    fun getBook(bookNumber: Int): Book? {
        return books.getOrNull(bookNumber)
    }
}
