package com.simplifymoney.qa.util;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Picks which follow-up option to tap. The tester's judgement is encoded as an ordered list of
 * preferred answers per test case; the first preference that matches a visible option wins.
 */
public final class AnswerJudge {
    /** Option chips are short; longer strings are answer prose, not choices. */
    static final int MAX_OPTION_LENGTH = 60;

    private AnswerJudge() {}

    public static Optional<String> pick(List<String> visibleOptions, List<String> preferredAnswers) {
        if (preferredAnswers == null) return Optional.empty();
        for (String preferred : preferredAnswers) {
            String p = norm(preferred);
            // exact match first, then contains, so "Yes" does not grab "Yes, but later" when "Yes" exists
            for (String option : visibleOptions) {
                if (option.length() <= MAX_OPTION_LENGTH && norm(option).equals(p)) return Optional.of(option);
            }
            for (String option : visibleOptions) {
                if (option.length() <= MAX_OPTION_LENGTH && norm(option).contains(p)) return Optional.of(option);
            }
        }
        return Optional.empty();
    }

    public static boolean looksLikeQuestion(List<String> answerTexts) {
        for (int i = answerTexts.size() - 1; i >= 0; i--) {
            String s = answerTexts.get(i).trim();
            if (s.length() > MAX_OPTION_LENGTH) return s.endsWith("?");
        }
        return !answerTexts.isEmpty() && answerTexts.get(answerTexts.size() - 1).trim().endsWith("?");
    }

    static String norm(String s) {
        return s.toLowerCase(Locale.ROOT).replace('₹', ' ').replaceAll("\\s+", " ").trim();
    }
}
