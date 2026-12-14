package ru.mephi.qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class WikipediaHomePage {
    private static final By WIDGET_PROMPT = By.xpath("//*[@text='A Faster way to Search']");
    private static final By CLOSE_PROMPT = AppiumBy.accessibilityId("Close");

    private final AndroidDriver driver;
    private final Duration timeout;
    private final String appPackage;
    private final By searchTab;
    private final By searchBar;

    public WikipediaHomePage(AndroidDriver driver, Duration timeout, String appPackage) {
        this.driver = driver;
        this.timeout = timeout;
        this.appPackage = appPackage;
        searchTab = By.xpath("//*[@resource-id='" + appPackage + ":id/main_nav_tab_container']"
                + "//*[@text='Search']");
        searchBar = AppiumBy.id(appPackage + ":id/search_text_view");
    }

    public WikipediaSearchPage openSearch() {
        WebDriverWait wait = new WebDriverWait(driver, timeout);
        wait.until(ExpectedConditions.elementToBeClickable(searchTab)).click();
        wait.until(browser -> {
            if (!browser.findElements(WIDGET_PROMPT).isEmpty()) {
                browser.findElement(CLOSE_PROMPT).click();
            }
            return ExpectedConditions.elementToBeClickable(searchBar).apply(browser);
        }).click();
        return new WikipediaSearchPage(driver, timeout, appPackage);
    }
}
