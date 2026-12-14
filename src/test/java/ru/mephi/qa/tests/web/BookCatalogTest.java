package ru.mephi.qa.tests.web;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ru.mephi.qa.config.TestConfig;
import ru.mephi.qa.pages.web.BookPage;
import ru.mephi.qa.pages.web.CatalogPage;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

public final class BookCatalogTest {
    private static final String FEATURED_BOOK = "A Light in the Attic";

    private ChromeDriver driver;
    private CatalogPage catalog;
    private String baseUrl;

    @BeforeClass
    public void startBrowser() {
        TestConfig config = new TestConfig();
        baseUrl = config.get("web.baseUrl");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000");
        if (Boolean.parseBoolean(config.get("web.headless"))) {
            options.addArguments("--headless");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
        catalog = new CatalogPage(driver, config.timeout("web.timeoutSeconds"));
    }

    @BeforeMethod
    public void openCatalog() {
        catalog.open(baseUrl);
    }

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(description = "Главная страница показывает каталог и первую подборку книг")
    public void homeShowsBookCatalog() {
        assertEquals(catalog.heading(), "All products", "Заголовок каталога");
        List<String> titles = catalog.bookTitles();
        assertEquals(titles.size(), 20, "Число карточек на первой странице");
        assertTrue(titles.contains(FEATURED_BOOK), "Ожидаемая книга есть в каталоге");
    }

    @DataProvider
    public Object[][] categories() {
        return new Object[][]{
                {"Travel", "It's Only the Himalayas"},
                {"Poetry", FEATURED_BOOK}
        };
    }

    @Test(dataProvider = "categories", description = "Меню открывает нужную категорию с ожидаемой книгой")
    public void categoryShowsExpectedBook(String category, String expectedBook) {
        catalog.chooseCategory(category);

        assertEquals(catalog.heading(), category, "Заголовок выбранной категории");
        assertTrue(catalog.bookTitles().contains(expectedBook), "Книга входит в категорию " + category);
    }

    @Test(description = "Кнопки пагинации меняют список книг и возвращают на первую страницу")
    public void paginationMovesForwardAndBack() {
        List<String> firstPage = catalog.bookTitles();
        assertEquals(catalog.pageNumber(), "Page 1 of 50", "Номер начальной страницы");

        catalog.nextPage();
        assertEquals(catalog.pageNumber(), "Page 2 of 50", "Номер следующей страницы");
        assertNotEquals(catalog.bookTitles(), firstPage, "На второй странице другой набор книг");

        catalog.previousPage();
        assertEquals(catalog.pageNumber(), "Page 1 of 50", "Номер после возврата");
        assertEquals(catalog.bookTitles(), firstPage, "После возврата показан исходный список");
    }

    @Test(description = "Карточка книги показывает название, цену и наличие")
    public void productPageShowsBookDetails() {
        BookPage book = catalog.openBook(FEATURED_BOOK);

        assertEquals(book.title(), FEATURED_BOOK, "Полное название книги");
        assertEquals(book.price(), "£51.77", "Цена книги в каталоге");
        assertTrue(book.availability().startsWith("In stock"), "Книга есть в наличии");
    }

    @Test(description = "Хлебные крошки карточки открывают категорию книги")
    public void breadcrumbOpensBookCategory() {
        CatalogPage category = catalog.openBook(FEATURED_BOOK).openCategoryFromBreadcrumb();

        assertEquals(category.heading(), "Poetry", "Категория в хлебных крошках");
        assertTrue(category.bookTitles().contains(FEATURED_BOOK), "Книга есть в открытой категории");
    }
}
