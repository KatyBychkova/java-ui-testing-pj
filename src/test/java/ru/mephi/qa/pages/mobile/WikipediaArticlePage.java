package ru.mephi.qa.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class WikipediaArticlePage {
    private final WebDriverWait wait;

    public WikipediaArticlePage(AndroidDriver driver, Duration timeout) {
        this.wait = new WebDriverWait(driver, timeout);
    }

    public String visibleHeading(String title) {
        // The heading has no Android resource ID. Scope its text to the article WebView.
        By heading = By.xpath("//android.webkit.WebView//*[@text=\"" + title + "\"]");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(heading)).getText();
    }
}
