package com.languagebuddy.app;

import com.languagebuddy.app.engine.SrsEngine;
import org.junit.Test;
import static org.junit.Assert.*;

public class SrsEngineTest {

    @Test
    public void testFirstGoodReviewSetsOneDayInterval() {
        long now = 1_700_000_000_000L;
        SrsEngine.ReviewResult res = SrsEngine.calculateNextReview(0, 0, 2.5, 4, now);
        assertEquals(1, res.repetitions);
        assertEquals(1, res.intervalDays);
        assertEquals(now + SrsEngine.MILLIS_PER_DAY, res.nextReviewTime);
    }

    @Test
    public void testSecondGoodReviewSetsSixDayInterval() {
        long now = 1_700_000_000_000L;
        SrsEngine.ReviewResult res = SrsEngine.calculateNextReview(1, 1, 2.5, 4, now);
        assertEquals(2, res.repetitions);
        assertEquals(6, res.intervalDays);
        assertEquals(now + (6 * SrsEngine.MILLIS_PER_DAY), res.nextReviewTime);
    }

    @Test
    public void testAgainResetsRepetitionsAndSchedulesShortReview() {
        long now = 1_700_000_000_000L;
        SrsEngine.ReviewResult res = SrsEngine.calculateNextReview(3, 15, 2.5, 1, now);
        assertEquals(0, res.repetitions);
        assertEquals(1, res.intervalDays);
        assertEquals(now + (10L * 60L * 1000L), res.nextReviewTime);
    }

    @Test
    public void testEaseFactorNeverDropsBelowMinimum() {
        long now = 1_700_000_000_000L;
        SrsEngine.ReviewResult res = SrsEngine.calculateNextReview(0, 0, 1.3, 0, now);
        assertTrue(res.easeFactor >= 1.3);
    }
}
