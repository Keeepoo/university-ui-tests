# Автотесты Books to Scrape и Wikipedia Android

Учебный проект: Java 11+, Maven, Selenium WebDriver, TestNG и Appium Java Client. Без сложной архитектуры: Page Object, базовые классы запуска и завершения сессии, конфигурация и два набора тестов.

## Покрытие

| ID | Проверка | Ожидаемый результат |
| --- | --- | --- |
| WEB-01 | Главная страница | Заголовок All products, 20 книг |
| WEB-02 | Категории Travel и Poetry (DataProvider) | Правильный заголовок, URL категории, 11/19 книг |
| WEB-03 | Карточка первой книги | Заголовок совпадает с каталогом, цена £51.77, наличие, UPC |
| WEB-04 | Следующая страница | Page 2 of 50, другой первый товар, 20 книг |
| WEB-05 | Предыдущая страница | Page 1 of 50 и исходный первый товар |
| WEB-06 | Хлебные крошки карточки | Возврат в общий каталог |
| WEB-07 | Цены и наличие | Все 20 карточек содержат цену и In stock |
| MOB-01 | Главный экран | После onboarding доступен поиск |
| MOB-02 | Поиск двух статей (DataProvider) | Найден точный заголовок Java (programming language) / Selenium (software) |
| MOB-03 | Открытие статьи | Заголовок Java (programming language) найден внутри WebView статьи |
| MOB-04 | Очистка поиска | Пустая строка и отсутствие результатов |

Итого: 7 веб-сценариев (8 запусков) и 4 мобильных (5 запусков). Каждый тест получает отдельную сессию; зависимости между тестами отсутствуют. Используются явные ожидания, implicit wait = 0, Thread.sleep отсутствует. Поиск и корзина на выбранном демонстрационном сайте не реализованы, поэтому тестируются реально работающие переходы и отображение каталога.

## Требования

- JDK 11 или выше (для обычной работы рекомендуется JDK 17), Maven 3.9+.
- Google Chrome и интернет. ChromeDriver загружает встроенный Selenium Manager; отдельно устанавливать WebDriverManager не нужно.
- Для Android: Node.js 22, npm, Android Studio с Android SDK, Platform Tools и эмулятором; Appium Server 2.19.0 и UiAutomator2 4.2.3.
- Отдельный тестовый эмулятор Android 14 / API 34, разрешение по умолчанию, английский язык (English US), доступ к Wikipedia. Это целевое окружение, а не утверждение о проведённом мобильном прогоне.

Версии Selenium 4.27.0, Appium Java Client 9.3.0 и TestNG 7.10.2 закреплены в `pom.xml`. Selenium BOM фиксирует транзитивные Selenium-зависимости Appium.

## Быстрый запуск веб-тестов

Откройте папку проекта в IntelliJ IDEA как Maven-проект либо выполните из неё:

```bash
java -version
mvn -version
mvn test
```

По умолчанию Chrome работает без окна. С видимым окном:

```bash
mvn test -Dweb.headless=false
```

В IntelliJ IDEA можно запустить `src/test/resources/testng-web.xml` или отдельный метод `CatalogTest`. Первый запуск дольше из-за загрузки зависимостей и драйвера.

## Подготовка Android

1. В Android Studio → SDK Manager установите Android SDK Platform 34, Platform Tools, Build Tools, Emulator и образ Android 14. Создайте и запустите AVD (например, Pixel 6). На Apple Silicon выбирайте arm64, на Intel/AMD — x86_64.
2. Задайте `JAVA_HOME` и `ANDROID_HOME`; добавьте `$ANDROID_HOME/platform-tools` в `PATH`. Например, на macOS SDK обычно расположен в `$HOME/Library/Android/sdk`. `adb devices` должен показывать устройство со статусом `device`.
3. Установите Appium и совместимую закреплённую версию драйвера:

```bash
npm install -g appium@2.19.0
appium driver install uiautomator2@4.2.3
appium driver doctor uiautomator2
```

Если UiAutomator2 другой версии уже установлен, используйте отдельное окружение Appium либо переустановите драйвер в тестовом окружении. Не устанавливайте произвольно последнюю major-версию драйвера поверх Appium 2.

4. Скачайте официальный APK [Wikipedia stable 50626-r-2026-12-16](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk). Другие версии доступны в [официальном каталоге](https://releases.wikimedia.org/mobile/android/wikipedia/stable/). Alpha-сборка из GitHub использует другой пакет и для конфигурации по умолчанию не подходит.
5. Установите APK, указав свой путь:

```bash
adb devices
adb -s emulator-5554 install -r /absolute/path/wikipedia-50626-r-2026-12-16.apk
```

6. В отдельном терминале запустите сервер и оставьте его работающим:

```bash
appium --address 127.0.0.1 --port 4723
```

7. Запустите тесты:

```bash
mvn test -Pmobile -Dmobile.udid=emulator-5554
```

Если приложение не установлено, можно передать APK самому Appium:

```bash
mvn test -Pmobile -Dmobile.app=/absolute/path/wikipedia-50626-r-2026-12-16.apk
```

Для всех тестов: `mvn test -Pall`. Без профиля `mobile` или `all` устройство и Appium не требуются. Мобильные тесты также запускаются через `testng-mobile.xml` в IDE после подготовки окружения.

**Изоляция мобильных тестов:** `noReset=false` очищает данные Wikipedia перед сценарием; onboarding пропускается автоматически. Используйте отдельный тестовый эмулятор, а не приложение с личными сохранениями. Язык capabilities — `en`, локаль — `US`. При запуске на физическом устройстве заранее выберите English US и передайте его серийный номер через `mobile.udid`.

## Настройки

Файл: `src/test/resources/config.properties`. Любое значение можно переопределить через `-Dимя=значение`.

| Параметр | По умолчанию | Назначение |
| --- | --- | --- |
| web.baseUrl | https://books.toscrape.com/ | Адрес каталога |
| web.headless | true | Chrome без окна |
| web.timeout | 20 | Ожидание элемента в секундах |
| mobile.serverUrl | http://127.0.0.1:4723/ | Appium 2 без `/wd/hub` |
| mobile.udid | emulator-5554 | Серийный номер из adb devices |
| mobile.deviceName | Android Emulator | Название устройства |
| mobile.appPackage | org.wikipedia | Пакет stable Wikipedia |
| mobile.appActivity | org.wikipedia.main.MainActivity | Стартовая Activity |
| mobile.timeout | 40 | Ожидание мобильного элемента |
| mobile.app | пусто | Необязательный абсолютный путь к APK |

## Структура

```text
src/test/java/ru/university/
  pages/web/          CatalogPage, BookPage
  pages/mobile/       WikipediaPage
  tests/web/          BaseWebTest, CatalogTest
  tests/mobile/       BaseMobileTest, WikipediaTest
  utils/              Config, Artifacts
src/test/resources/   config.properties, testng-{web,mobile,all}.xml
.github/workflows/    web-tests.yml
```

Page Object содержит действия и локаторы, тесты — ожидаемые результаты и TestNG asserts. При ошибке сохраняются PNG и исходный код страницы/экрана в `target/artifacts`. Сессия закрывается в `@AfterMethod(alwaysRun=true)`, включая случаи провала проверки.

## Отчёты и фактическая проверка

После запуска откройте `target/surefire-reports/index.html` или `emailable-report.html`. XML-отчёты предназначены для CI; сообщения об ошибках есть также в TXT. Результаты реальной проверки при подготовке проекта записаны в [VALIDATION.md](VALIDATION.md). Фактический результат попытки запуска сохранён в `docs/sample-report/web-run.txt`: ошибка создания сессии Chrome, тестовые проверки не выполнялись. Успешный UI-отчёт не подменялся примером.

Мобильные тесты требуют прогона на устройстве перед сдачей: наличие кода и успешная компиляция не подтверждают стабильность UI-сценариев. После прогона дополните VALIDATION.md версией Android, APK, именем AVD, результатами и повторите мобильный набор для проверки стабильности. При изменении UI приложения корректируйте локаторы в WikipediaPage по фактическому XML экрана из Appium Inspector.

## Частые проблемы

- `SessionNotCreatedException` в Chrome: проверьте доступ Selenium Manager к серверам загрузки и соответствие ChromeDriver версии Chrome. При необходимости укажите `-Dwebdriver.chrome.driver=/path/to/chromedriver`.
- Appium connection refused: проверьте, что сервер запущен, адрес и порт совпадают с конфигурацией.
- Устройство offline/unauthorized: дождитесь загрузки эмулятора или разрешите USB debugging на телефоне.
- `ANDROID_HOME` / `JAVA_HOME` отсутствуют: настройте переменные в терминале, из которого запускается Appium.
- Не найдена статья: проверьте интернет на эмуляторе и английский язык Wikipedia.
- Не найден заголовок: проверьте XML экрана; тест ищет его внутри `page_web_view`, а не в поисковой выдаче. Версия APK может изменить структуру accessibility.
- Падение веб-проверки цены/числа книг: данные публичного стенда могли измениться; сначала проверьте сайт вручную.

## GitHub и сдача

В проект включён GitHub Actions workflow: он запускает веб-тесты на push/PR и прикладывает отчёты даже при ошибке. Android в CI не запускается: для него требуется отдельный эмулятор. Workflow ещё должен быть проверен в вашем репозитории.

Создайте пустой репозиторий в своём GitHub и выполните из папки проекта, заменив URL:

```bash
git init
git add .
git commit -m "Add Selenium and Appium university tests"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/university-ui-tests.git
git push -u origin main
```

Публикация автоматически не выполнялась: целевой репозиторий не указан. Для сдачи нужны ссылка на репозиторий, успешные веб- и мобильный отчёты и заполненная информация о фактическом устройстве.

## Источники

- [Books to Scrape](https://books.toscrape.com/) — публичный демонстрационный каталог.
- [Appium Java Client: совместимость](https://github.com/appium/java-client#compatibility-matrix).
- [UiAutomator2 4.2.3](https://github.com/appium/appium-uiautomator2-driver/tree/v4.2.3) — требования окружения.
- [Официальные исходники Wikipedia](https://github.com/wikimedia/apps-android-wikipedia) — идентификаторы поиска, onboarding, результатов и WebView. Сверка исходников не заменяет прогон выбранного APK.
