package com.simplifymoney.qa.util;

import com.simplifymoney.qa.driver.DriverFactory;
import org.openqa.selenium.OutputType;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Saves a screenshot and the page source to reports/ when a test fails. */
public class FailureScreenshotListener implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        if (DriverFactory.get() == null) return;
        try {
            Path dir = Path.of("reports");
            Files.createDirectories(dir);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            String base = result.getName() + "-" + stamp;
            Object[] params = result.getParameters();
            if (params.length > 0) base += "-" + params[0].toString().split(" ")[0];
            byte[] png = DriverFactory.get().getScreenshotAs(OutputType.BYTES);
            Files.write(dir.resolve(base + ".png"), png);
            Files.writeString(dir.resolve(base + ".xml"), DriverFactory.get().getPageSource());
            System.out.println("Failure evidence saved: reports/" + base + ".png");
        } catch (Exception e) {
            System.err.println("Could not capture failure evidence: " + e.getMessage());
        }
    }
}
