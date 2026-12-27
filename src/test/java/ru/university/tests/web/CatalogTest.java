package ru.university.tests.web;

import org.testng.annotations.*;
import ru.university.pages.web.*;
import static org.testng.Assert.*;

public class CatalogTest extends BaseWebTest {
    @Test(description = "WEB-01: Главная страница и 20 книг")
    public void homeShowsCatalog() {
        CatalogPage page = new CatalogPage(driver).open();
        assertEquals(page.heading(), "All products");
        assertEquals(page.bookCount(), 20);
    }
    @DataProvider public Object[][] categories() { return new Object[][] {{"Travel", 11}, {"Poetry", 19}}; }
    @Test(dataProvider = "categories", description = "WEB-02: Переход в категорию")
    public void categoryNavigation(String category, int expectedCount) {
        CatalogPage page = new CatalogPage(driver).open().category(category);
        assertEquals(page.heading(), category);
        assertEquals(page.bookCount(), expectedCount);
        assertTrue(driver.getCurrentUrl().contains("/category/books/"));
    }
    @Test(description = "WEB-03: Открытие карточки и проверка данных книги")
    public void bookDetails() {
        CatalogPage catalog = new CatalogPage(driver).open();
        String expectedTitle = catalog.firstTitle();
        BookPage book = catalog.openFirstBook();
        assertEquals(book.title(), expectedTitle);
        assertEquals(book.price(), "£51.77");
        assertTrue(book.availability().contains("In stock"));
        assertEquals(book.upc(), "a897fe39b1053632");
    }
    @Test(description = "WEB-04: Следующая страница")
    public void nextPage() {
        CatalogPage page = new CatalogPage(driver).open();
        String firstTitle = page.firstTitle();
        page.next();
        assertEquals(page.pageNumber(), "Page 2 of 50");
        assertNotEquals(page.firstTitle(), firstTitle);
        assertEquals(page.bookCount(), 20);
    }
    @Test(description = "WEB-05: Возврат на предыдущую страницу")
    public void previousPage() {
        CatalogPage page = new CatalogPage(driver).open();
        String firstTitle = page.firstTitle();
        page.next().previous();
        assertEquals(page.pageNumber(), "Page 1 of 50");
        assertEquals(page.firstTitle(), firstTitle);
    }
    @Test(description = "WEB-06: Возврат из карточки через хлебные крошки")
    public void breadcrumbNavigation() {
        CatalogPage page = new CatalogPage(driver).open().openFirstBook().goHome();
        assertEquals(page.heading(), "All products");
        assertEquals(page.bookCount(), 20);
    }
    @Test(description = "WEB-07: Цена и наличие у каждой книги")
    public void cardsShowPriceAndAvailability() {
        CatalogPage page = new CatalogPage(driver).open();
        assertEquals(page.bookCount(), 20);
        assertTrue(page.allCardsHavePriceAndAvailability(), "Каждая книга должна иметь цену и статус наличия");
    }
}
