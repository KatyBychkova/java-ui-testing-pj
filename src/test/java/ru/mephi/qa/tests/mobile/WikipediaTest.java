package ru.mephi.qa.tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ru.mephi.qa.config.TestConfig;
import ru.mephi.qa.pages.mobile.WikipediaArticlePage;
import ru.mephi.qa.pages.mobile.WikipediaHomePage;
import ru.mephi.qa.pages.mobile.WikipediaSearchPage;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public final class WikipediaTest {
    private static final String SOLAR_SYSTEM = "Solar System";

    private AndroidDriver driver;
    private WikipediaHomePage home;
    private String appPackage;

    @BeforeClass
    public void startAppiumSession() throws MalformedURLException {
        TestConfig config = new TestConfig();
        appPackage = config.get("mobile.appPackage");
        Duration timeout = config.timeout("mobile.timeoutSeconds");
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName(config.get("mobile.deviceName"))
                .setAppPackage(appPackage)
                .setAppActivity(config.get("mobile.appActivity"))
                .setAppWaitActivity(appPackage + ".*")
                .setAppWaitDuration(Duration.ofSeconds(60))
                .setUiautomator2ServerInstallTimeout(Duration.ofSeconds(120))
                .setUiautomator2ServerLaunchTimeout(Duration.ofSeconds(120))
                .setNoReset(true);
        options.setCapability("appium:forceAppLaunch", true);

        String udid = config.get("mobile.udid");
        if (!udid.isEmpty()) {
            options.setUdid(udid);
        }

        String apk = config.get("mobile.apk");
        if (!apk.isEmpty()) {
            Path apkPath = Path.of(apk).toAbsolutePath().normalize();
            if (!Files.isRegularFile(apkPath)) {
                throw new IllegalArgumentException("Wikipedia APK was not found: " + apkPath);
            }
            options.setApp(apkPath.toString());
        }

        driver = new AndroidDriver(URI.create(config.get("mobile.serverUrl")).toURL(), options);
        home = new WikipediaHomePage(driver, timeout, appPackage);
    }

    @BeforeMethod
    public void startWikipedia() {
        driver.activateApp(appPackage);
    }

    @AfterMethod(alwaysRun = true)
    public void stopWikipedia() {
        if (driver != null) {
            driver.terminateApp(appPackage);
        }
    }

    @AfterClass(alwaysRun = true)
    public void closeAppiumSession() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(description = "С главного экрана открывается пустое поле поиска")
    public void homeOpensSearch() {
        assertTrue(home.openSearch().isQueryEmpty(), "После открытия поле поиска пустое");
    }

    @DataProvider
    public Object[][] queries() {
        return new Object[][]{
                {"Solar Syste", SOLAR_SYSTEM},
                {"Andromeda Galax", "Andromeda Galaxy"}
        };
    }

    @Test(dataProvider = "queries", description = "По префиксу заголовка находится ожидаемая статья")
    public void searchShowsMatchingArticle(String query, String expectedTitle) {
        WikipediaSearchPage search = home.openSearch();
        search.enterQuery(query);

        assertEquals(search.resultTitle(expectedTitle), expectedTitle, "Заголовок в выдаче");
    }

    @Test(description = "Открывается статья с заголовком выбранного результата")
    public void selectedResultOpensArticle() {
        WikipediaSearchPage search = home.openSearch();
        search.enterQuery("Solar Syste");

        WikipediaArticlePage article = search.openResult(SOLAR_SYSTEM);

        assertEquals(article.visibleHeading(SOLAR_SYSTEM), SOLAR_SYSTEM, "Заголовок открытой статьи");
    }

    @Test(description = "Кнопка очистки убирает запрос и поисковый результат")
    public void clearSearchRemovesQueryAndResult() {
        WikipediaSearchPage search = home.openSearch();
        search.enterQuery("Andromeda Galax");
        assertEquals(search.resultTitle("Andromeda Galaxy"), "Andromeda Galaxy", "Статья до очистки");

        search.clearQuery();

        assertTrue(search.isQueryEmpty(), "Запрос очищен");
        assertTrue(search.isResultHidden("Andromeda Galaxy"), "Выдача очищена");
    }
}
