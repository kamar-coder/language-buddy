package com.languagebuddy.app.engine;

import java.text.Normalizer;
import java.util.Locale;

public class AnswerChecker {

    public enum MatchType {
        EXACT,
        ALMOST_ACCENT,
        INCORRECT
    }

    public static String cleanBasic(String input) {
        if (input == null) return "";
        return input.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[¿¡?!.,;:]", "")
                .replaceAll("\\s+", " ");
    }

    public static String stripAccents(String input) {
        String normalized = Normalizer.normalize(cleanBasic(input), Normalizer.Form.NFD);
        return normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

    public static MatchType evaluate(String userInput, String expected) {
        String basicUser = cleanBasic(userInput);
        String basicExpected = cleanBasic(expected);

        if (basicUser.isEmpty()) {
            return MatchType.INCORRECT;
        }
        if (basicUser.equals(basicExpected)) {
            return MatchType.EXACT;
        }
        if (stripAccents(basicUser).equals(stripAccents(basicExpected))) {
            return MatchType.ALMOST_ACCENT;
        }
        return MatchType.INCORRECT;
    }
}
