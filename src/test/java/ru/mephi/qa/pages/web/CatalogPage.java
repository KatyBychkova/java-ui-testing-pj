package ru.mephi.qa.pages.web;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class CatalogPage {
    private static final By HEADING = By.cssSelector(".page-header h1");
    private static final By CATEGORY_LINKS = By.cssSelector(".side_categories a");
    private static final By BOOK_LINKS = By.cssSelector("article.product_pod h3 a");
    private static final By PAGE_NUMBER = By.cssSelector(".pager .current");
    private static final By NEXT_PAGE = By.cssSelector(".pager .next a");
    private static final By PREVIOUS_PAGE = By.cssSelector(".pager .previous a");

    private final WebDriver driver;
    private final Duration timeout;
    private final WebDriverWait wait;

    public CatalogPage(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.timeout = timeout;
        this.wait = new WebDriverWait(driver, timeout);
    }

    public void open(String baseUrl) {
        driver.get(baseUrl);
        heading();
    }

    public String heading() {
        return visible(HEADING).getText();
    }

    public List<String> bookTitles() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(BOOK_LINKS))
                .stream()
                .map(link -> link.getDomAttribute("title"))
                .toList();
    }

    public void chooseCategory(String category) {
        wait.withMessage("Catalog category: " + category).until(browser ->
                browser.findElements(CATEGORY_LINKS).stream()
                        .filter(link -> category.equals(link.getText()))
                        .filter(WebElement::isDisplayed)
                        .findFirst()
                        .orElse(null)
        ).click();
    }

    public String pageNumber() {
        return visible(PAGE_NUMBER).getText();
    }

    public void nextPage() {
        changePage(NEXT_PAGE);
    }

    public void previousPage() {
        changePage(PREVIOUS_PAGE);
    }

    public BookPage openBook(String title) {
        By book = By.cssSelector("article.product_pod h3 a[title=\"" + title + "\"]");
        wait.until(ExpectedConditions.elementToBeClickable(book)).click();
        return new BookPage(driver, timeout);
    }

    private void changePage(By link) {
        WebElement oldNumber = visible(PAGE_NUMBER);
        wait.until(ExpectedConditions.elementToBeClickable(link)).click();
        wait.until(ExpectedConditions.stalenessOf(oldNumber));
    }

    private WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
}
