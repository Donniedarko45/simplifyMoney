package com.simplifymoney.qa.pages;

import com.simplifymoney.qa.config.Config;
import com.simplifymoney.qa.util.ScreenText;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.nativekey.AndroidKey;
import io.appium.java_client.android.nativekey.KeyEvent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Page object for the Kuber.AI chat screen in the Simplify Money Android app.
 * Locators match on visible text / content-desc taken from config.properties, so copy changes
 * are fixed in config, not code. Verify them once with Appium Inspector against your app build.
 */
public class KuberChatPage {
    private final AndroidDriver driver;
    private final WebDriverWait wait;

    private static final By CHAT_INPUT = By.className("android.widget.EditText");

    public KuberChatPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.getInt("timeout.element")));
    }

    // ---------- locators ----------

    private static By textContains(String value) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().textContains(\"" + value.replace("\"", "\\\"") + "\")");
    }

    private static By descContains(String value) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().descriptionContains(\"" + value.replace("\"", "\\\"") + "\")");
    }

    private static By exactText(String value) {
        return AppiumBy.androidUIAutomator(
                "new UiSelector().text(\"" + value.replace("\"", "\\\"") + "\")");
    }

    private Optional<WebElement> findByTextOrDesc(String value) {
        List<WebElement> byText = driver.findElements(textContains(value));
        if (!byText.isEmpty()) return Optional.of(byText.get(0));
        List<WebElement> byDesc = driver.findElements(descContains(value));
        return byDesc.isEmpty() ? Optional.empty() : Optional.of(byDesc.get(0));
    }

    // ---------- navigation ----------

    public KuberChatPage open() {
        if (isChatInputVisible()) return this;
        WebElement entry = wait.until(d -> findByTextOrDesc(Config.get("locator.kuberEntryText")).orElse(null));
        entry.click();
        wait.until(d -> isChatInputVisible());
        return this;
    }

    public void startNewChat() {
        findByTextOrDesc(Config.get("locator.newChatText")).ifPresent(WebElement::click);
        wait.until(d -> isChatInputVisible());
    }

    public boolean isChatInputVisible() {
        return !driver.findElements(CHAT_INPUT).isEmpty();
    }

    // ---------- Deep Think ----------

    private WebElement deepThinkToggle() {
        return wait.until(d -> findByTextOrDesc(Config.get("locator.deepThinkText")).orElse(null));
    }

    /** Empty when the app does not expose the state through checked/selected attributes. */
    public Optional<Boolean> isDeepThinkOn() {
        WebElement t = deepThinkToggle();
        if ("true".equals(t.getAttribute("checked")) || "true".equals(t.getAttribute("selected"))) {
            return Optional.of(true);
        }
        if ("true".equals(t.getAttribute("checkable"))) return Optional.of(false);
        return Optional.empty();
    }

    /** Turns Deep Think on or off. Taps only when the current state is known to differ. */
    public void setDeepThink(boolean on) {
        Optional<Boolean> state = isDeepThinkOn();
        if (state.isEmpty()) {
            // state not readable: assume a fresh chat starts with Deep Think off
            if (on) deepThinkToggle().click();
            return;
        }
        if (state.get() != on) {
            deepThinkToggle().click();
            wait.until(d -> isDeepThinkOn().map(s -> s == on).orElse(true));
        }
    }

    // ---------- conversation ----------

    public List<String> snapshot() {
        return ScreenText.fromPageSource(driver.getPageSource());
    }

    public void send(String message) {
        WebElement input = wait.until(d -> d.findElements(CHAT_INPUT).stream().findFirst().orElse(null));
        input.click();
        input.clear();
        input.sendKeys(message);
        tapSend();
    }

    /** True when a send control was found and tapped. */
    public boolean tapSend() {
        Optional<WebElement> send = driver.findElements(descContains(Config.get("locator.sendDesc")))
                .stream().findFirst();
        if (send.isPresent()) {
            send.get().click();
            return true;
        }
        driver.pressKey(new KeyEvent(AndroidKey.ENTER));
        return false;
    }

    public boolean isSendEnabled() {
        return driver.findElements(descContains(Config.get("locator.sendDesc"))).stream()
                .findFirst().map(WebElement::isEnabled).orElse(false);
    }

    public void tapOption(String optionText) {
        List<WebElement> exact = driver.findElements(exactText(optionText));
        if (!exact.isEmpty()) {
            exact.get(exact.size() - 1).click(); // last = newest message
            return;
        }
        driver.findElements(descContains(optionText)).stream().reduce((a, b) -> b)
                .orElseThrow(() -> new IllegalStateException("Option not found: " + optionText))
                .click();
    }

    /**
     * Waits until Kuber's reply has stopped streaming: the thinking indicator is gone and the new
     * on-screen text has not changed for response.stableSeconds. Returns the new strings in order.
     */
    public List<String> waitForAnswer(List<String> baseline, String sentMessage, Duration timeout) {
        Duration stableFor = Duration.ofSeconds(Config.getInt("response.stableSeconds"));
        String thinking = Config.get("locator.thinkingText").toLowerCase();
        Instant deadline = Instant.now().plus(timeout);
        List<String> last = List.of();
        Instant lastChange = Instant.now();

        while (Instant.now().isBefore(deadline)) {
            List<String> fresh = ScreenText.newSince(baseline, snapshot());
            fresh.removeIf(s -> s.equals(sentMessage));
            boolean stillThinking = fresh.stream().anyMatch(s -> s.toLowerCase().startsWith(thinking));
            if (!fresh.equals(last)) {
                last = fresh;
                lastChange = Instant.now();
            } else if (!fresh.isEmpty() && !stillThinking
                    && Duration.between(lastChange, Instant.now()).compareTo(stableFor) >= 0) {
                return fresh;
            }
            pause(1000);
        }
        throw new AssertionError("No complete answer within " + timeout.toSeconds() + "s. Last seen: " + last);
    }

    private static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
