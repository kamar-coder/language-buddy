package com.languagebuddy.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.languagebuddy.app.data.DatabaseHelper;
import com.languagebuddy.app.model.Lesson;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextView tvDueCount;
    private TextView tvMasteredCount;
    private TextView tvTotalCards;
    private MaterialButton btnSmartReview;
    private LinearLayout lessonsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        tvDueCount = findViewById(R.id.tvDueCount);
        tvMasteredCount = findViewById(R.id.tvMasteredCount);
        tvTotalCards = findViewById(R.id.tvTotalCards);
        btnSmartReview = findViewById(R.id.btnSmartReview);
        lessonsContainer = findViewById(R.id.lessonsContainer);

        btnSmartReview.setOnClickListener(v -> {
            int due = db.countDueCards(System.currentTimeMillis());
            if (due == 0) {
                Toast.makeText(this, "All caught up! Pick any lesson below to practice.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("MODE", "SRS_DUE");
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        long now = System.currentTimeMillis();
        int due = db.countDueCards(now);
        int mastered = db.countMasteredCards();
        int total = db.countTotalCards();

        tvDueCount.setText(String.valueOf(due));
        tvMasteredCount.setText(String.valueOf(mastered));
        tvTotalCards.setText(String.valueOf(total));

        if (due > 0) {
            btnSmartReview.setText("Smart SRS Review (" + due + " due)");
        } else {
            btnSmartReview.setText("All Caught Up!");
        }

        lessonsContainer.removeAllViews();
        List<Lesson> lessons = db.getAllLessons();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (Lesson lesson : lessons) {
            View item = inflater.inflate(R.layout.item_lesson, lessonsContainer, false);
            TextView tvTitle = item.findViewById(R.id.tvLessonTitle);
            TextView tvDesc = item.findViewById(R.id.tvLessonDescription);
            TextView tvProg = item.findViewById(R.id.tvLessonProgress);

            int done = db.countMasteredInLesson(lesson.id);
            int count = db.countTotalInLesson(lesson.id);

            tvTitle.setText(lesson.title);
            tvDesc.setText(lesson.description);
            tvProg.setText(done + " / " + count);

            item.setOnClickListener(v -> {
                Intent intent = new Intent(this, LessonActivity.class);
                intent.putExtra("LESSON_ID", lesson.id);
                startActivity(intent);
            });

            lessonsContainer.addView(item);
        }
    }
}
