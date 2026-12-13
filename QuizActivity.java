package com.languagebuddy.app;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.languagebuddy.app.data.DatabaseHelper;
import com.languagebuddy.app.engine.AnswerChecker;
import com.languagebuddy.app.engine.SrsEngine;
import com.languagebuddy.app.model.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class QuizActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private TextToSpeech tts;
    private boolean ttsReady = false;

    private List<Card> sessionCards;
    private List<Card> allCardsPool;
    private int currentIndex = 0;
    private boolean lastAnswerCorrect = false;

    private TextView tvQuizProgress, tvModeBadge, tvPrompt, tvHint;
    private LinearLayout typingContainer, choicesContainer;
    private EditText etUserAnswer;
    private MaterialButton btnCheckAnswer, btnSpeakAnswer, btnRateAgain, btnRateGood, btnRateEasy;
    private MaterialCardView feedbackCard;
    private TextView tvFeedbackTitle, tvCorrectAnswer, tvFeedbackNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        db = new DatabaseHelper(this);
        allCardsPool = db.getAllCards();

        String mode = getIntent().getStringExtra("MODE");
        if ("SRS_DUE".equals(mode)) {
            sessionCards = db.getDueCards(System.currentTimeMillis());
        } else {
            int lessonId = getIntent().getIntExtra("LESSON_ID", 1);
            sessionCards = db.getCardsForLesson(lessonId);
        }

        if (sessionCards == null || sessionCards.isEmpty()) {
            Toast.makeText(this, "No cards available for this session.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        Collections.shuffle(sessionCards);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int res = tts.setLanguage(new Locale("es", "ES"));
                ttsReady = (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED);
            }
        });

        bindViews();
        loadCurrentCard();
    }

    private void bindViews() {
        findViewById(R.id.btnCloseQuiz).setOnClickListener(v -> finish());
        tvQuizProgress = findViewById(R.id.tvQuizProgress);
        tvModeBadge = findViewById(R.id.tvModeBadge);
        tvPrompt = findViewById(R.id.tvPrompt);
        tvHint = findViewById(R.id.tvHint);

        typingContainer = findViewById(R.id.typingContainer);
        choicesContainer = findViewById(R.id.choicesContainer);
        etUserAnswer = findViewById(R.id.etUserAnswer);
        btnCheckAnswer = findViewById(R.id.btnCheckAnswer);

        feedbackCard = findViewById(R.id.feedbackCard);
        tvFeedbackTitle = findViewById(R.id.tvFeedbackTitle);
        tvCorrectAnswer = findViewById(R.id.tvCorrectAnswer);
        tvFeedbackNote = findViewById(R.id.tvFeedbackNote);
        btnSpeakAnswer = findViewById(R.id.btnSpeakAnswer);

        btnRateAgain = findViewById(R.id.btnRateAgain);
        btnRateGood = findViewById(R.id.btnRateGood);
        btnRateEasy = findViewById(R.id.btnRateEasy);

        btnCheckAnswer.setOnClickListener(v -> evaluateTypedAnswer());
        btnSpeakAnswer.setOnClickListener(v -> speak(sessionCards.get(currentIndex).targetText));

        btnRateAgain.setOnClickListener(v -> recordSrsAndAdvance(1));
        btnRateGood.setOnClickListener(v -> recordSrsAndAdvance(4));
        btnRateEasy.setOnClickListener(v -> recordSrsAndAdvance(5));
    }

    private void loadCurrentCard() {
        if (currentIndex >= sessionCards.size()) {
            Toast.makeText(this, "Session complete! Progress saved offline.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        Card card = sessionCards.get(currentIndex);
        tvQuizProgress.setText("Card " + (currentIndex + 1) + " / " + sessionCards.size());
        tvPrompt.setText(card.nativeText);
        tvHint.setText("Tip: " + card.literalNote);

        feedbackCard.setVisibility(View.GONE);
        etUserAnswer.setText("");

        // Alternate between Active Recall (typing) and Multiple Choice
        boolean useMultipleChoice = (currentIndex % 2 == 0);
        if (useMultipleChoice) {
            tvModeBadge.setText("MULTIPLE CHOICE");
            typingContainer.setVisibility(View.GONE);
            choicesContainer.setVisibility(View.VISIBLE);
            buildChoices(card);
        } else {
            tvModeBadge.setText("ACTIVE RECALL (TYPE IT)");
            choicesContainer.setVisibility(View.GONE);
            typingContainer.setVisibility(View.VISIBLE);
            btnCheckAnswer.setEnabled(true);
        }
    }

    private void buildChoices(Card correctCard) {
        choicesContainer.removeAllViews();
        List<String> options = new ArrayList<>();
        options.add(correctCard.targetText);

        List<Card> distractors = new ArrayList<>(allCardsPool);
        Collections.shuffle(distractors);
        for (Card c : distractors) {
            if (options.size() >= 4) break;
            if (!c.targetText.equals(correctCard.targetText)) {
                options.add(c.targetText);
            }
        }
        Collections.shuffle(options);

        for (String opt : options) {
            MaterialButton btn = new MaterialButton(this);
            btn.setText(opt);
            btn.setAllCaps(false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = 16;
            btn.setLayoutParams(lp);
            btn.setOnClickListener(v -> {
                disableChoiceButtons();
                boolean correct = opt.equals(correctCard.targetText);
                showFeedback(correct ? AnswerChecker.MatchType.EXACT : AnswerChecker.MatchType.INCORRECT, correctCard);
            });
            choicesContainer.addView(btn);
        }
    }

    private void disableChoiceButtons() {
        for (int i = 0; i < choicesContainer.getChildCount(); i++) {
            choicesContainer.getChildAt(i).setEnabled(false);
        }
    }

    private void evaluateTypedAnswer() {
        Card card = sessionCards.get(currentIndex);
        String userText = etUserAnswer.getText().toString();
        AnswerChecker.MatchType match = AnswerChecker.evaluate(userText, card.targetText);
        btnCheckAnswer.setEnabled(false);
        showFeedback(match, card);
    }

    private void showFeedback(AnswerChecker.MatchType match, Card card) {
        feedbackCard.setVisibility(View.VISIBLE);
        tvCorrectAnswer.setText(card.targetText);
        tvFeedbackNote.setText(card.literalNote);

        if (match == AnswerChecker.MatchType.EXACT) {
            lastAnswerCorrect = true;
            tvFeedbackTitle.setText("Correct!");
            tvFeedbackTitle.setTextColor(ContextCompat.getColor(this, R.color.success));
        } else if (match == AnswerChecker.MatchType.ALMOST_ACCENT) {
            lastAnswerCorrect = true;
            tvFeedbackTitle.setText("Correct! (Watch the accent marks)");
            tvFeedbackTitle.setTextColor(ContextCompat.getColor(this, R.color.warning));
        } else {
            lastAnswerCorrect = false;
            tvFeedbackTitle.setText("Not quite — review the answer:");
            tvFeedbackTitle.setTextColor(ContextCompat.getColor(this, R.color.error));
        }
        speak(card.targetText);
    }

    private void recordSrsAndAdvance(int quality) {
        Card card = sessionCards.get(currentIndex);
        SrsEngine.ReviewResult res = SrsEngine.calculateNextReview(
                card.repetitions,
                card.intervalDays,
                card.easeFactor,
                quality,
                System.currentTimeMillis()
        );
        db.updateCardSrs(card.id, res, lastAnswerCorrect && quality >= 3);
        currentIndex++;
        loadCurrentCard();
    }

    private void speak(String text) {
        if (ttsReady && tts != null) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "quiz_" + System.currentTimeMillis());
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
