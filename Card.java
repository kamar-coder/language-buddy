package com.languagebuddy.app.model;

public class Card {
    public int id;
    public int lessonId;
    public String nativeText;
    public String targetText;
    public String literalNote;
    public int repetitions;
    public int intervalDays;
    public double easeFactor;
    public long nextReviewTime;
    public int timesCorrect;
    public int timesWrong;

    public Card(int id, int lessonId, String nativeText, String targetText, String literalNote,
                int repetitions, int intervalDays, double easeFactor, long nextReviewTime,
                int timesCorrect, int timesWrong) {
        this.id = id;
        this.lessonId = lessonId;
        this.nativeText = nativeText;
        this.targetText = targetText;
        this.literalNote = literalNote;
        this.repetitions = repetitions;
        this.intervalDays = intervalDays;
        this.easeFactor = easeFactor;
        this.nextReviewTime = nextReviewTime;
        this.timesCorrect = timesCorrect;
        this.timesWrong = timesWrong;
    }
}
