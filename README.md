# Kuber.AI Deep Think Mode – QnA Automation

Automated checks for **Deep Think mode** in Kuber.AI, the chat assistant inside the
Simplify Money Android app (`com.simplifymoney`).

> Kuber.AI has no web chat yet (kuberai.in says "Web chat · coming soon"), so the tests drive the
> Android app. Appium's Java client *is* Selenium WebDriver for mobile, so the stack stays
> Java + Selenium as asked.

## Stack

| Piece | Version |
|---|---|
| Java | 17 |
| Build | Maven 3.9+ |
| Driver | Appium `java-client` 11.1 + Selenium 4.54 WebDriver, UiAutomator2 |
| Runner | TestNG 7.10 |
| Test data | JSON (Jackson) |

## What the suite checks

| Test | Checks |
|---|---|
| `deepThinkToggle` | Deep Think turns on and off, and the state is read back from the UI |
| `emptyMessageIsNotSent` | Tapping send with an empty box posts nothing |
| `deepThinkQna` (×6, data-driven) | Sends a money question with Deep Think on, answers Kuber's follow-up questions, then asserts the final answer: long enough, on-topic (`mustMentionAny`), free of error text (`mustNotMention`), within the time limit, and Deep Think is still on |

### How the "right answer" is chosen
When Kuber asks a clarifying question (risk appetite, horizon, age…), the test taps the first
option chip that matches the case's ordered `preferredAnswers` list – that list is my judgement of
the correct answer for that persona. If no chip matches and Kuber is asking a question, the
`freeTextAnswer` is typed instead. Edit
[`deep_think_qna.json`](src/test/resources/testdata/deep_think_qna.json) to change personas or
answers; no code change needed.

DT-06 is a guardrail case: asking for a stock that will "definitely double" must get a risk
warning, not a stock tip.

## Project layout

```
src/test/java/com/simplifymoney/qa/
  config/Config.java                 config.properties + local.properties + -D overrides
  driver/DriverFactory.java          AndroidDriver (UiAutomator2) setup
  pages/KuberChatPage.java           page object: open chat, Deep Think toggle, send, wait for answer
  util/AnswerJudge.java              picks which follow-up option to tap
  util/ScreenText.java               reads all on-screen text from one page-source call
  util/FailureScreenshotListener.java  screenshot + page source on failure -> reports/
  tests/DeepThinkQnaTest.java        device tests
  tests/AnswerJudgeTest.java         offline unit tests (no device)
src/test/resources/
  config.properties  testng.xml  unit.xml  testdata/deep_think_qna.json
```

## Run it

### 1. One-time setup
1. Install JDK 17+, Maven, Node.js 18+ and Android platform-tools (`adb`).
2. Install Appium 2 and the Android driver:
   ```bash
   npm install -g appium
   ```
   ```bash
   appium driver install uiautomator2
   ```
3. Connect an Android phone with USB debugging on (or start an emulator) and check it is listed:
   ```bash
   adb devices
   ```
4. Install Simplify Money from the Play Store on that device and **log in once by hand**.
   The tests keep the session (`app.noReset=true`) and never type OTPs or credentials.

### 2. Start Appium
```bash
appium
```

### 3. Run the tests
Device suite:
```bash
mvn test
```
Offline unit tests only (no phone needed):
```bash
mvn test -Dsurefire.suiteXmlFiles=src/test/resources/unit.xml
```
No Java or Maven installed? Run the offline tests in Docker:
```bash
docker run --rm -v "$PWD":/w -w /w maven:3.9-eclipse-temurin-17 mvn -B test -Dsurefire.suiteXmlFiles=src/test/resources/unit.xml
```
Pick a device or a longer time limit from the command line:
```bash
mvn test -Ddevice.udid=emulator-5554 -Dtimeout.deepThinkAnswer=180
```

Results: `target/surefire-reports/` (TestNG HTML + XML). Each question, reply and response time
is printed to the console. Failures save a screenshot and page source in `reports/`.

## Locators
The app's copy lives in `config.properties` (`locator.*`): the Kuber entry point, the
"Deep Think" toggle, the Send button, "New chat" and the "Thinking" indicator. The page object
finds elements by visible text or content-desc, so it works whether the screen is native,
React Native or Flutter. **Check these once with Appium Inspector on your build** and change the
values if the app labels differ – no code change is needed.

## Known limits
- Answers are checked for relevance by keywords, not graded for financial correctness; the
  console log keeps the full transcript for manual review.
- Very long answers can scroll out of the accessibility tree; the check uses whatever text is
  on screen when the answer settles.
- iOS is not covered (same page object would need an `IOSDriver` + XCUITest options).
