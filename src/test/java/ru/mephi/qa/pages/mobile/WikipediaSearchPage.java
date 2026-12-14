package ru.mephi.qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class WikipediaSearchPage {
    private static final String SEARCH_PROMPT = "Search Wikipedia";

    private final AndroidDriver driver;
    private final Duration timeout;
    private final WebDriverWait wait;
    private final By queryField;
    private final By clearButton;

    public WikipediaSearchPage(AndroidDriver driver, Duration timeout, String appPackage) {
        this.driver = driver;
        this.timeout = timeout;
        this.wait = new WebDriverWait(driver, timeout);
        queryField = AppiumBy.id(appPackage + ":id/search_src_text");
        clearButton = AppiumBy.id(appPackage + ":id/search_close_btn");
    }

    public String queryText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(queryField)).getText();
    }

    public void enterQuery(String query) {
        wait.until(ExpectedConditions.elementToBeClickable(queryField)).sendKeys(query);
        wait.until(ExpectedConditions.textToBe(queryField, query));
    }

    public String resultTitle(String title) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(result(title))).getText();
    }

    public WikipediaArticlePage openResult(String title) {
        wait.until(ExpectedConditions.elementToBeClickable(result(title))).click();
        return new WikipediaArticlePage(driver, timeout);
    }

    public void clearQuery() {
        wait.until(ExpectedConditions.elementToBeClickable(clearButton)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(clearButton));
    }

    public boolean isQueryEmpty() {
        // Android can report the EditText hint as its text when the field is empty.
        String text = queryText();
        return text.isEmpty() || SEARCH_PROMPT.equals(text);
    }

    public boolean isResultHidden(String title) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(result(title)));
    }

    private By result(String title) {
        return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + title + "\")");
    }
}
