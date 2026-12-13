package com.languagebuddy.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.languagebuddy.app.engine.SrsEngine;
import com.languagebuddy.app.model.Card;
import com.languagebuddy.app.model.Lesson;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "language_buddy.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE lessons (" +
                "id INTEGER PRIMARY KEY, " +
                "title TEXT NOT NULL, " +
                "description TEXT NOT NULL, " +
                "grammar_note TEXT NOT NULL)");

        db.execSQL("CREATE TABLE cards (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "lesson_id INTEGER NOT NULL, " +
                "native_text TEXT NOT NULL, " +
                "target_text TEXT NOT NULL, " +
                "literal_note TEXT NOT NULL, " +
                "repetitions INTEGER DEFAULT 0, " +
                "interval_days INTEGER DEFAULT 0, " +
                "ease_factor REAL DEFAULT 2.5, " +
                "next_review_time INTEGER DEFAULT 0, " +
                "times_correct INTEGER DEFAULT 0, " +
                "times_wrong INTEGER DEFAULT 0, " +
                "FOREIGN KEY(lesson_id) REFERENCES lessons(id))");

        seedInitialCourse(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS cards");
        db.execSQL("DROP TABLE IF EXISTS lessons");
        onCreate(db);
    }

    private void seedInitialCourse(SQLiteDatabase db) {
        // Lesson 1
        insertLesson(db, 1,
                "1. Essential Greetings",
                "Natural greetings, polite expressions, and daily conversation starters.",
                "Spanish uses inverted question marks (¿) and exclamation marks (¡) at the start of sentences. " +
                "Use 'usted' for polite/formal situations and 'tú' with friends. Notice how 'Buenos días' (Good morning) is always plural!");

        insertCard(db, 1, "Good morning", "Buenos días", "Literally: 'Good days' (always plural)");
        insertCard(db, 1, "How are you?", "¿Cómo estás?", "Informal ('tú' form of estar)");
        insertCard(db, 1, "Nice to meet you", "Mucho gusto", "Literally: 'Much pleasure'");
        insertCard(db, 1, "Thank you very much", "Muchas gracias", "Literally: 'Many thanks'");
        insertCard(db, 1, "Excuse me / Sorry", "Disculpe", "Polite way to get attention or apologize");

        // Lesson 2
        insertLesson(db, 2,
                "2. Ordering Food & Drinks",
                "Confidently order at cafes and restaurants without sounding robotic.",
                "Instead of saying 'Quiero...' (I want...), polite speakers use 'Quisiera...' (I would like...) or 'Me gustaría...'. " +
                "Also watch noun gender: 'un café' (masculine) vs 'una mesa' (feminine).");

        insertCard(db, 2, "I would like a coffee, please", "Quisiera un café, por favor", "'Quisiera' is much more polite than 'Quiero'");
        insertCard(db, 2, "A table for two", "Una mesa para dos", "'Mesa' is feminine, so it uses 'una'");
        insertCard(db, 2, "The bill, please", "La cuenta, por favor", "Literally: 'The account/bill, please'");
        insertCard(db, 2, "Water without gas", "Agua sin gas", "Still water (non-sparkling)");
        insertCard(db, 2, "It is delicious", "Está delicioso", "Use 'estar' (not 'ser') to describe how food tastes right now");

        // Lesson 3
        insertLesson(db, 3,
                "3. Getting Around & Travel",
                "Ask for directions, find places, and navigate confidently.",
                "In Spanish, ALWAYS use the verb 'estar' (está / están) for physical locations—even permanent ones like buildings or cities! " +
                "Example: '¿Dónde está el baño?' (Where is the bathroom?).");

        insertCard(db, 3, "Where is the bathroom?", "¿Dónde está el baño?", "'Está' is used for all locations");
        insertCard(db, 3, "To the right", "A la derecha", "Direction phrase ('la derecha' = the right)");
        insertCard(db, 3, "To the left", "A la izquierda", "Direction phrase ('la izquierda' = the left)");
        insertCard(db, 3, "How much does it cost?", "¿Cuánto cuesta?", "From the verb 'costar' (to cost)");
        insertCard(db, 3, "I need help", "Necesito ayuda", "'Necesito' = I need; 'ayuda' = help");
    }

    private void insertLesson(SQLiteDatabase db, int id, String title, String desc, String grammar) {
        ContentValues cv = new ContentValues();
        cv.put("id", id);
        cv.put("title", title);
        cv.put("description", desc);
        cv.put("grammar_note", grammar);
        db.insert("lessons", null, cv);
    }

    private void insertCard(SQLiteDatabase db, int lessonId, String nativeText, String targetText, String note) {
        ContentValues cv = new ContentValues();
        cv.put("lesson_id", lessonId);
        cv.put("native_text", nativeText);
        cv.put("target_text", targetText);
        cv.put("literal_note", note);
        cv.put("next_review_time", 0);
        db.insert("cards", null, cv);
    }

    public List<Lesson> getAllLessons() {
        List<Lesson> lessons = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, title, description, grammar_note FROM lessons ORDER BY id ASC", null);
        try {
            while (c.moveToNext()) {
                lessons.add(new Lesson(c.getInt(0), c.getString(1), c.getString(2), c.getString(3)));
            }
        } finally {
            c.close();
        }
        return lessons;
    }

    public Lesson getLessonById(int lessonId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, title, description, grammar_note FROM lessons WHERE id = ?",
                new String[]{String.valueOf(lessonId)});
        try {
            if (c.moveToFirst()) {
                return new Lesson(c.getInt(0), c.getString(1), c.getString(2), c.getString(3));
            }
        } finally {
            c.close();
        }
        return null;
    }

    public List<Card> getCardsForLesson(int lessonId) {
        return queryCards("SELECT * FROM cards WHERE lesson_id = ? ORDER BY id ASC",
                new String[]{String.valueOf(lessonId)});
    }

    public List<Card> getDueCards(long nowMillis) {
        return queryCards("SELECT * FROM cards WHERE next_review_time <= ? ORDER BY next_review_time ASC LIMIT 10",
                new String[]{String.valueOf(nowMillis)});
    }

    public List<Card> getAllCards() {
        return queryCards("SELECT * FROM cards ORDER BY id ASC", null);
    }

    private List<Card> queryCards(String sql, String[] args) {
        List<Card> cards = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(sql, args);
        try {
            while (c.moveToNext()) {
                cards.add(new Card(
                        c.getInt(0), c.getInt(1), c.getString(2), c.getString(3),
                        c.getString(4), c.getInt(5), c.getInt(6), c.getDouble(7),
                        c.getLong(8), c.getInt(9), c.getInt(10)
                ));
            }
        } finally {
            c.close();
        }
        return cards;
    }

    public void updateCardSrs(int cardId, SrsEngine.ReviewResult result, boolean wasCorrect) {
        SQLiteDatabase db = getWritableDatabase();
        String col = wasCorrect ? "times_correct = times_correct + 1" : "times_wrong = times_wrong + 1";
        db.execSQL("UPDATE cards SET repetitions = ?, interval_days = ?, ease_factor = ?, next_review_time = ?, " +
                        col + " WHERE id = ?",
                new Object[]{result.repetitions, result.intervalDays, result.easeFactor, result.nextReviewTime, cardId});
    }

    public int countDueCards(long nowMillis) {
        return singleIntQuery("SELECT COUNT(*) FROM cards WHERE next_review_time <= ?",
                new String[]{String.valueOf(nowMillis)});
    }

    public int countMasteredCards() {
        return singleIntQuery("SELECT COUNT(*) FROM cards WHERE repetitions >= 2", null);
    }

    public int countTotalCards() {
        return singleIntQuery("SELECT COUNT(*) FROM cards", null);
    }

    public int countMasteredInLesson(int lessonId) {
        return singleIntQuery("SELECT COUNT(*) FROM cards WHERE lesson_id = ? AND repetitions >= 1",
                new String[]{String.valueOf(lessonId)});
    }

    public int countTotalInLesson(int lessonId) {
        return singleIntQuery("SELECT COUNT(*) FROM cards WHERE lesson_id = ?",
                new String[]{String.valueOf(lessonId)});
    }

    private int singleIntQuery(String sql, String[] args) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(sql, args);
        try {
            if (c.moveToFirst()) return c.getInt(0);
        } finally {
            c.close();
        }
        return 0;
    }
}
