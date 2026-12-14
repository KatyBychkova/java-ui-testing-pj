# Итоговый проект по тестированию сервисов и приложений

Учебный проект на Java 17 и TestNG. Веб-набор проверяет каталог Books to Scrape через Selenium WebDriver. Мобильный набор проверяет поиск и открытие статей в официальном Android-приложении Wikipedia через Appium.

## Сценарии

| Набор | Сценарий | Что проверяем |
| --- | --- | --- |
| Веб | Открытие каталога | Заголовок, 20 карточек на первой странице и наличие ожидаемой книги |
| Веб | Выбор категории | Заголовок категории и книга в списке. Данные `Travel` и `Poetry` передаются через `@DataProvider` |
| Веб | Пагинация | Номера страниц, смена списка на второй странице и восстановление списка после возврата |
| Веб | Открытие карточки | Полное название, цена и наличие книги `A Light in the Attic` |
| Веб | Навигация из карточки | Ссылка в хлебных крошках открывает категорию книги |
| Android | Открытие поиска | С главного экрана открывается пустое поле поиска |
| Android | Поиск по префиксу | В выдаче появляется нужная статья. Через `@DataProvider` проверяются `Solar System` и `Andromeda Galaxy` |
| Android | Открытие статьи | Заголовок статьи совпадает с выбранным результатом |
| Android | Очистка запроса | Поле становится пустым, результат пропадает из выдачи |

Всего 5 веб-сценариев и 4 мобильных сценария. С учётом параметризации TestNG выполняет 6 веб-тестов и 5 мобильных тестов.

## Структура и зависимости

- `src/test/java/ru/mephi/qa/pages/web` и `pages/mobile` содержат Page Object с локаторами, действиями и явными ожиданиями `WebDriverWait`.
- `src/test/java/ru/mephi/qa/tests/web` и `tests/mobile` содержат сценарии, проверки TestNG и методы запуска и остановки драйверов.
- [config.properties](src/test/resources/config.properties) задаёт параметры среды. При одинаковом ключе параметр Java `-D` имеет приоритет.
- `src/test/resources/testng-*.xml` определяют веб-, мобильный и общий наборы.

Maven загружает зависимости из Maven Central. [pom.xml](pom.xml) фиксирует Selenium 4.39.0, Appium Java Client 10.0.0 и TestNG 7.11.0. Maven Surefire 3.5.4 запускает наборы и сохраняет отчёты. Совместимые версии компонентов Selenium закреплены через Selenium BOM. [Таблица совместимости Appium Java Client](https://github.com/appium/java-client#compatibility-matrix)

## Запуск веб-тестов

1. Установите JDK 17 или новее, Maven 3.9 и Google Chrome. Проверьте конфигурацию командами `java -version` и `mvn -version`.
2. Откройте терминал в папке с `pom.xml` и запустите веб-набор.

   ```powershell
   mvn test
   ```

Chrome по умолчанию запускается без окна. При первом запуске Selenium Manager скачивает подходящий ChromeDriver. Нужен сетевой доступ к Maven Central, источнику ChromeDriver и учебному сайту. [Selenium Manager](https://www.selenium.dev/documentation/selenium_manager/) · [Books to Scrape](https://books.toscrape.com/)

Чтобы видеть Chrome во время прогона, отключите режим без окна.

```powershell
mvn test "-Dweb.headless=false"
```

## Запуск мобильных тестов

Понадобятся JDK 17, Maven 3.9, Node.js 22 LTS (22.12 или новее в ветке 22), npm 10+, Android SDK и эмулятор или физическое устройство. Устройство должно иметь доступ к Wikipedia. [Требования Appium 3](https://appium.io/docs/en/v3/quickstart/requirements/) · [Требования UiAutomator2](https://appium.github.io/appium-uiautomator2-driver/latest/getting-started/)

1. В Android Studio через **SDK Manager** установите Android SDK Platform-Tools, Build-Tools и Android Emulator. В **Device Manager** создайте AVD с образом Android 14 (API 34, Google APIs), запустите его и проверьте, что `adb devices` показывает статус `device`. Для физического устройства включите отладку по USB и подтвердите подключение на самом устройстве. Укажите `JAVA_HOME` и `ANDROID_HOME`, добавьте папку `platform-tools` в `PATH`.
2. Скачайте официальный APK [Wikipedia 50624](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50624-r-2026-12-11.apk) и установите его на тестовое устройство. Для нескольких устройств добавьте к команде `adb` параметр `-s` с нужным серийным номером.

   ```powershell
   adb install -r "C:/Downloads/wikipedia-50624-r-2026-12-11.apk"
   ```

3. Откройте Wikipedia на устройстве один раз, пройдите начальную настройку и оставьте **English** основным языком Wikipedia. Если устройство показывает интерфейс на другом языке, переключите язык устройства или приложения на английский. Закройте приветственные и сезонные окна до появления главного экрана. Тесты проверяют английские заголовки и подписи.
4. Установите сервер и драйвер, проверьте окружение и оставьте Appium запущенным в отдельном терминале.

   ```powershell
   npm install -g appium@3.2.0
   appium driver install uiautomator2@7.0.0
   appium driver doctor uiautomator2
   appium --address 127.0.0.1 --port 4723
   ```

5. Во втором терминале, в каталоге проекта, запустите мобильный набор.

   ```powershell
   mvn test -Pmobile
   ```

Если подключено несколько устройств, передайте идентификатор из `adb devices`, например `mvn test -Pmobile "-Dmobile.udid=emulator-5554"`.

Оба набора можно запустить одной командой при работающем Appium и готовом устройстве.

```powershell
mvn test -Pall
```

В IntelliJ IDEA импортируйте проект как Maven и запустите нужный `testng-*.xml` как конфигурацию TestNG.

## Параметры запуска

| Ключ | Значение по умолчанию | Назначение |
| --- | --- | --- |
| `web.baseUrl` | `https://books.toscrape.com/` | Адрес каталога |
| `web.headless` | `true` | Запуск Chrome без окна |
| `web.timeoutSeconds` | `12` | Ожидание веб-элементов в секундах |
| `mobile.serverUrl` | `http://127.0.0.1:4723` | Базовый URL Appium |
| `mobile.deviceName` | `Android` | Имя устройства в capabilities |
| `mobile.udid` | пусто | Серийный номер из `adb devices` |
| `mobile.appPackage`, `mobile.appActivity` | `org.wikipedia`, `org.wikipedia.main.MainActivity` | Пакет и стартовая Activity |
| `mobile.apk` | пусто | Путь к APK на компьютере с локальным Appium. При пустом значении используется установленное приложение |
| `mobile.timeoutSeconds` | `30` | Ожидание мобильных элементов в секундах |

Пример передачи APK и увеличенного времени ожидания. Начальную настройку приложения выполните один раз до прогона.

```powershell
mvn test -Pmobile "-Dmobile.apk=C:/Downloads/wikipedia-50624-r-2026-12-11.apk" "-Dmobile.timeoutSeconds=45"
```

## Отчёты

После запуска откройте `target/surefire-reports/web/index.html`, `target/surefire-reports/mobile/index.html` или `target/surefire-reports/all/index.html` в зависимости от набора. В тех же папках есть краткий HTML-отчёт `emailable-report.html` и XML-отчёты для CI. Результат совместного прогона `mvn test -Pall` приведён ниже.

```text
Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
```

Проект проверен на Windows 11 с JDK 17.0.12 и Maven 3.9.12. Веб-набор выполнен в Chrome 158.0.8127.108 без окна. Мобильный набор выполнен на эмуляторе Android 14 (API 34, Google APIs, x86_64) с Wikipedia 50624, Appium 3.2.0 и UiAutomator2 7.0.0.
