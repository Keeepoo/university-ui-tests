package ru.university.tests.mobile;

import org.testng.annotations.*;
import ru.university.pages.mobile.WikipediaPage;
import static org.testng.Assert.*;

public class WikipediaTest extends BaseMobileTest {
    @Test(description = "MOB-01: Главный экран после пропуска onboarding")
    public void homeScreen() { assertTrue(new WikipediaPage(driver).ready().searchVisible()); }
    @DataProvider public Object[][] articles() { return new Object[][] {{"Java (programming language)"}, {"Selenium (software)"}}; }
    @Test(dataProvider = "articles", description = "MOB-02: Поиск точной статьи")
    public void searchArticle(String title) {
        WikipediaPage page = new WikipediaPage(driver).ready().search(title);
        assertEquals(page.resultTitle(title), title);
    }
    @Test(description = "MOB-03: Открытие статьи и заголовок внутри страницы")
    public void openArticleAndCheckTitle() {
        String title = "Java (programming language)";
        WikipediaPage page = new WikipediaPage(driver).ready().search(title).openResult(title);
        assertEquals(page.articleTitle(title), title);
    }
    @Test(description = "MOB-04: Очистка строки поиска и исчезновение результатов")
    public void clearSearch() {
        WikipediaPage page = new WikipediaPage(driver).ready().search("Java (programming language)");
        assertTrue(page.resultCount() > 0);
        page.clearSearch();
        assertEquals(page.query(), "");
        assertEquals(page.resultCount(), 0);
    }
}
