package com.languagebuddy.app;

import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.languagebuddy.app.data.DatabaseHelper;
import com.languagebuddy.app.model.Card;
import com.languagebuddy.app.model.Lesson;

import java.util.List;
import java.util.Locale;

public class LessonActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private int lessonId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lesson);

        db = new DatabaseHelper(this);
        lessonId = getIntent().getIntExtra("LESSON_ID", 1);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int res = tts.setLanguage(new Locale("es", "ES"));
                ttsReady = (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED);
            }
        });

        MaterialButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        TextView tvHeaderTitle = findViewById(R.id.tvHeaderTitle);
        TextView tvGrammarNote = findViewById(R.id.tvGrammarNote);
        LinearLayout cardsContainer = findViewById(R.id.cardsContainer);
        MaterialButton btnStartQuiz = findViewById(R.id.btnStartQuiz);

        Lesson lesson = db.getLessonById(lessonId);
        if (lesson != null) {
            tvHeaderTitle.setText(lesson.title);
            tvGrammarNote.setText(lesson.grammarNote);
        }

        List<Card> cards = db.getCardsForLesson(lessonId);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Card card : cards) {
            View item = inflater.inflate(R.layout.item_phrase, cardsContainer, false);
            TextView tvTarget = item.findViewById(R.id.tvTargetPhrase);
            TextView tvNative = item.findViewById(R.id.tvNativePhrase);
            TextView tvNote = item.findViewById(R.id.tvLiteralBreakdown);
            MaterialButton btnListen = item.findViewById(R.id.btnListen);

            tvTarget.setText(card.targetText);
            tvNative.setText(card.nativeText);
            tvNote.setText(card.literalNote);

            btnListen.setOnClickListener(v -> speak(card.targetText));
            cardsContainer.addView(item);
        }

        btnStartQuiz.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("MODE", "LESSON");
            intent.putExtra("LESSON_ID", lessonId);
            startActivity(intent);
        });
    }

    private void speak(String text) {
        if (ttsReady && tts != null) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "phrase_" + System.currentTimeMillis());
        } else {
            Toast.makeText(this, "Offline Spanish voice not installed on device.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
