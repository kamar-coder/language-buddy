package com.languagebuddy.app.engine;

/**
 * SuperMemo-2 (SM-2) Spaced Repetition Engine.
 * Quality scale:
 *   0-2: Forgot / Again (resets repetition streak, review soon)
 *   3:   Hard
 *   4:   Good
 *   5:   Easy
 */
public class SrsEngine {

    public static final long MILLIS_PER_DAY = 24L * 60L * 60L * 1000L;

    public static class ReviewResult {
        public final int repetitions;
        public final int intervalDays;
        public final double easeFactor;
        public final long nextReviewTime;

        public ReviewResult(int repetitions, int intervalDays, double easeFactor, long nextReviewTime) {
            this.repetitions = repetitions;
            this.intervalDays = intervalDays;
            this.easeFactor = easeFactor;
            this.nextReviewTime = nextReviewTime;
        }
    }

    public static ReviewResult calculateNextReview(int currentReps, int currentIntervalDays,
                                                   double currentEaseFactor, int quality, long nowMillis) {
        int clampedQuality = Math.max(0, Math.min(5, quality));
        int newReps;
        int newInterval;
        double newEase = currentEaseFactor;

        if (clampedQuality < 3) {
            // Reset repetitions so the learner practices this again shortly
            newReps = 0;
            newInterval = 1;
        } else {
            if (currentReps == 0) {
                newInterval = 1;
            } else if (currentReps == 1) {
                newInterval = 6;
            } else {
                newInterval = (int) Math.round(currentIntervalDays * currentEaseFactor);
            }
            newReps = currentReps + 1;
        }

        // Standard SM-2 ease factor update formula
        newEase = currentEaseFactor + (0.1 - (5 - clampedQuality) * (0.08 + (5 - clampedQuality) * 0.02));
        if (newEase < 1.3) {
            newEase = 1.3;
        }

        // If "Again", schedule 10 minutes from now for quick reinforcement
        long nextTime = (clampedQuality < 3)
                ? nowMillis + (10L * 60L * 1000L)
                : nowMillis + (newInterval * MILLIS_PER_DAY);

        return new ReviewResult(newReps, newInterval, newEase, nextTime);
    }
}
