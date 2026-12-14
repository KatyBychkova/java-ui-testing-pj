package ru.mephi.qa.pages.web;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class BookPage {
    private static final By TITLE = By.cssSelector(".product_main h1");
    private static final By PRICE = By.cssSelector(".product_main .price_color");
    private static final By AVAILABILITY = By.cssSelector(".product_main .availability");
    private static final By CATEGORY_LINK = By.cssSelector("ul.breadcrumb li:nth-last-child(2) a");

    private final WebDriver driver;
    private final Duration timeout;
    private final WebDriverWait wait;

    public BookPage(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.timeout = timeout;
        this.wait = new WebDriverWait(driver, timeout);
    }

    public String title() {
        return textOf(TITLE);
    }

    public String price() {
        return textOf(PRICE);
    }

    public String availability() {
        return textOf(AVAILABILITY);
    }

    public CatalogPage openCategoryFromBreadcrumb() {
        wait.until(ExpectedConditions.elementToBeClickable(CATEGORY_LINK)).click();
        return new CatalogPage(driver, timeout);
    }

    private String textOf(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }
}
