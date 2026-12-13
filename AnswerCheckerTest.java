package com.languagebuddy.app;

import com.languagebuddy.app.engine.AnswerChecker;
import org.junit.Test;
import static org.junit.Assert.*;

public class AnswerCheckerTest {

    @Test
    public void testExactMatchIgnoresPunctuationAndCase() {
        assertEquals(AnswerChecker.MatchType.EXACT,
                AnswerChecker.evaluate("buenos días", "Buenos días"));
        assertEquals(AnswerChecker.MatchType.EXACT,
                AnswerChecker.evaluate("cómo estás", "¿Cómo estás?"));
    }

    @Test
    public void testMissingAccentReturnsAlmostAccent() {
        assertEquals(AnswerChecker.MatchType.ALMOST_ACCENT,
                AnswerChecker.evaluate("buenos dias", "Buenos días"));
        assertEquals(AnswerChecker.MatchType.ALMOST_ACCENT,
                AnswerChecker.evaluate("como estas", "¿Cómo estás?"));
        assertEquals(AnswerChecker.MatchType.ALMOST_ACCENT,
                AnswerChecker.evaluate("donde esta el bano", "¿Dónde está el baño?"));
    }

    @Test
    public void testWrongAnswerReturnsIncorrect() {
        assertEquals(AnswerChecker.MatchType.INCORRECT,
                AnswerChecker.evaluate("buenas noches", "Buenos días"));
        assertEquals(AnswerChecker.MatchType.INCORRECT,
                AnswerChecker.evaluate("   ", "Buenos días"));
    }
}
