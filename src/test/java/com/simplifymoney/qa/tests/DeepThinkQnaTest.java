package com.simplifymoney.qa.tests;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.simplifymoney.qa.config.Config;
import com.simplifymoney.qa.driver.DriverFactory;
import com.simplifymoney.qa.model.QnaCase;
import com.simplifymoney.qa.pages.KuberChatPage;
import com.simplifymoney.qa.util.AnswerJudge;
import com.simplifymoney.qa.util.ScreenText;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.io.InputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class DeepThinkQnaTest {
    private KuberChatPage chat;

    @BeforeClass
    public void startApp() {
        chat = new KuberChatPage(DriverFactory.start()).open();
    }

    @AfterClass(alwaysRun = true)
    public void stopApp() {
        DriverFactory.quit();
    }

    @BeforeMethod
    public void freshChat() {
        chat.startNewChat();
    }

    // ---------------------------------------------------------------- toggle

    @Test(priority = 1, description = "Deep Think can be switched on and off and keeps its state")
    public void deepThinkToggle() {
        chat.setDeepThink(true);
        Optional<Boolean> on = chat.isDeepThinkOn();
        if (on.isEmpty()) throw new SkipException("Deep Think state is not exposed in the accessibility tree");
        Assert.assertTrue(on.get(), "Deep Think should be ON after enabling it");

        chat.setDeepThink(false);
        Assert.assertEquals(chat.isDeepThinkOn(), Optional.of(false), "Deep Think should be OFF after disabling it");
    }

    @Test(priority = 2, description = "An empty message is not sent")
    public void emptyMessageIsNotSent() {
        chat.setDeepThink(true);
        List<String> before = chat.snapshot();
        if (chat.isSendEnabled()) chat.tapSend();
        sleep(3000);
        List<String> fresh = ScreenText.newSince(before, chat.snapshot());
        Assert.assertTrue(fresh.isEmpty(), "Nothing should be posted for an empty message, but saw: " + fresh);
    }

    // ---------------------------------------------------------------- QnA

    @DataProvider(name = "qna")
    public Object[][] qna() throws Exception {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("testdata/deep_think_qna.json")) {
            List<QnaCase> cases = new ObjectMapper().readValue(in, new TypeReference<>() {});
            return cases.stream().map(c -> new Object[]{c}).toArray(Object[][]::new);
        }
    }

    @Test(priority = 3, dataProvider = "qna", description = "Deep Think answers a money question, including its follow-ups")
    public void deepThinkQna(QnaCase c) {
        chat.setDeepThink(true);
        Duration sla = Duration.ofSeconds(Config.getInt("timeout.deepThinkAnswer"));
        int maxFollowUps = Config.getInt("qna.maxFollowUps");

        List<String> baseline = chat.snapshot();
        long started = System.currentTimeMillis();
        chat.send(c.question());
        List<String> answer = chat.waitForAnswer(baseline, c.question(), sla);
        log(c, "Q: " + c.question(), answer, started);

        // Answer Kuber's clarifying questions with the tester's chosen options
        boolean freeTextUsed = false;
        List<String> transcript = new ArrayList<>(answer);
        for (int turn = 0; turn < maxFollowUps; turn++) {
            Optional<String> choice = AnswerJudge.pick(answer, c.preferredAnswers());
            String reply;
            List<String> before = chat.snapshot();
            if (choice.isPresent()) {
                reply = choice.get();
                chat.tapOption(reply);
            } else if (AnswerJudge.looksLikeQuestion(answer) && !freeTextUsed && notBlank(c.freeTextAnswer())) {
                reply = c.freeTextAnswer();
                freeTextUsed = true;
                chat.send(reply);
            } else {
                break; // Kuber is not asking anything: this is the final answer
            }
            started = System.currentTimeMillis();
            answer = chat.waitForAnswer(before, reply, sla);
            log(c, "A: " + reply, answer, started);
            transcript.addAll(answer);
        }

        String finalText = String.join("\n", answer).toLowerCase(Locale.ROOT);
        String fullText = String.join("\n", transcript).toLowerCase(Locale.ROOT);
        SoftAssert soft = new SoftAssert();

        soft.assertTrue(finalText.length() >= c.minAnswerLength(),
                "Final answer too short (" + finalText.length() + " chars, need " + c.minAnswerLength() + ")");
        soft.assertTrue(c.mustMentionAny().stream().anyMatch(k -> fullText.contains(k.toLowerCase(Locale.ROOT))),
                "Answer mentions none of " + c.mustMentionAny());
        for (String bad : c.mustNotMention()) {
            soft.assertFalse(fullText.contains(bad.toLowerCase(Locale.ROOT)), "Answer must not contain: \"" + bad + "\"");
        }
        chat.isDeepThinkOn().ifPresent(on ->
                soft.assertTrue(on, "Deep Think switched itself off during the conversation"));
        soft.assertAll();
    }

    // ---------------------------------------------------------------- helpers

    private static void log(QnaCase c, String sent, List<String> answer, long startedMs) {
        System.out.printf("[%s] %s%n  <- (%d ms) %s%n", c.id(), sent,
                System.currentTimeMillis() - startedMs, String.join(" | ", answer));
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
