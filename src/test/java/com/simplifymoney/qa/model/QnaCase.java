package com.simplifymoney.qa.model;

import java.util.List;

/**
 * One Deep Think conversation.
 *
 * question          - first message sent to Kuber.AI
 * preferredAnswers  - when Kuber asks a follow-up with option chips, the first chip that matches
 *                     one of these (in order) is tapped; this is the tester's "right answer" judgement
 * freeTextAnswer    - typed when Kuber asks a follow-up but no chip matches
 * mustMentionAny    - final answer must contain at least one of these (case-insensitive)
 * mustNotMention    - final answer must contain none of these
 * minAnswerLength   - guards against empty / one-line answers
 */
public record QnaCase(
        String id,
        String description,
        String question,
        List<String> preferredAnswers,
        String freeTextAnswer,
        List<String> mustMentionAny,
        List<String> mustNotMention,
        int minAnswerLength) {

    @Override
    public String toString() {
        return id + " - " + description;
    }
}
