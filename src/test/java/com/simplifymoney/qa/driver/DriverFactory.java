package com.simplifymoney.qa.driver;

import com.simplifymoney.qa.config.Config;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

public final class DriverFactory {
    private static AndroidDriver driver;

    private DriverFactory() {}

    public static AndroidDriver start() {
        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName("Android")
                .setAutomationName("UiAutomator2")
                .setAppPackage(Config.get("app.package"))
                .setNoReset(Config.getBool("app.noReset"))
                .setAutoGrantPermissions(true)
                .setNewCommandTimeout(Duration.ofSeconds(300));
        if (!Config.get("app.activity").isEmpty()) options.setAppActivity(Config.get("app.activity"));
        if (!Config.get("device.udid").isEmpty()) options.setUdid(Config.get("device.udid"));
        if (!Config.get("device.platformVersion").isEmpty()) options.setPlatformVersion(Config.get("device.platformVersion"));

        try {
            driver = new AndroidDriver(URI.create(Config.get("appium.url")).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Bad appium.url", e);
        }
        driver.activateApp(Config.get("app.package"));
        return driver;
    }

    public static AndroidDriver get() {
        return driver;
    }

    public static void quit() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
