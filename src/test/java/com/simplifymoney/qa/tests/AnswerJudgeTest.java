package com.simplifymoney.qa.tests;

import com.simplifymoney.qa.util.AnswerJudge;
import com.simplifymoney.qa.util.ScreenText;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;
import java.util.Optional;

/** Offline checks for the answer-picking and text-diff logic. No device needed. */
public class AnswerJudgeTest {

    @Test
    public void picksFirstPreferenceThatIsOnScreen() {
        List<String> screen = List.of("What is your risk appetite?", "Low", "Moderate", "High");
        Assert.assertEquals(AnswerJudge.pick(screen, List.of("Very high", "Moderate", "Low")), Optional.of("Moderate"));
    }

    @Test
    public void exactMatchBeatsContains() {
        List<String> screen = List.of("Yes, but later", "Yes", "No");
        Assert.assertEquals(AnswerJudge.pick(screen, List.of("yes")), Optional.of("Yes"));
    }

    @Test
    public void ignoresLongAnswerProse() {
        List<String> screen = List.of("A moderate allocation is usually suitable for someone with a five year horizon, but it depends.");
        Assert.assertEquals(AnswerJudge.pick(screen, List.of("moderate")), Optional.empty());
    }

    @Test
    public void rupeeSymbolIsIgnored() {
        Assert.assertEquals(AnswerJudge.pick(List.of("₹25,000 - ₹50,000"), List.of("25,000")),
                Optional.of("₹25,000 - ₹50,000"));
    }

    @Test
    public void detectsTrailingQuestion() {
        Assert.assertTrue(AnswerJudge.looksLikeQuestion(List.of(
                "Before I suggest a split, I need a little more detail. What is your monthly take-home salary?", "Skip")));
        Assert.assertFalse(AnswerJudge.looksLikeQuestion(List.of(
                "Keep six months of expenses as an emergency fund, then start a SIP in an index fund.")));
    }

    @Test
    public void newSinceIsAMultisetDifference() {
        List<String> before = List.of("Kuber.AI", "Hi", "Deep Think");
        List<String> after = List.of("Kuber.AI", "Hi", "Deep Think", "Hi", "Answer");
        Assert.assertEquals(ScreenText.newSince(before, after), List.of("Hi", "Answer"));
    }

    @Test
    public void parsesTextAndContentDesc() {
        String xml = "<hierarchy><node text='Hello' content-desc=''/><node text='' content-desc='Send'/></hierarchy>";
        Assert.assertEquals(ScreenText.fromPageSource(xml), List.of("Hello", "Send"));
    }
}
