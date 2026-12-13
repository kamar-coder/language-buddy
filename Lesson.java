package com.languagebuddy.app.model;

public class Lesson {
    public final int id;
    public final String title;
    public final String description;
    public final String grammarNote;

    public Lesson(int id, String title, String description, String grammarNote) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.grammarNote = grammarNote;
    }
}
