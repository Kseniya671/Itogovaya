
package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.DisplayName;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import pages.PinterestPage;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.DisplayName.class)
public class PinterestFunctionalTest extends BaseTest {

    private PinterestPage pinterest;

    @BeforeEach
    void openPinterest() {
        pinterest = new PinterestPage(driver);
        pinterest.openHome();
    }

    // TC-01. Проверка открытия главной страницы
    @Test
    @DisplayName("TC-01 Главная страница")
    void homepageOpens() {
        assertTrue(
                driver.getCurrentUrl().contains("pinterest.com"),
                "Главная страница Pinterest не открылась."
        );
    }

    // TC-02. Проверка заголовка страницы
    @Test
    @DisplayName("TC-02 Заголовок")
    void pageTitleIsCorrect() {
        assertTrue(
                driver.getTitle().toLowerCase().contains("pinterest"),
                "В заголовке страницы отсутствует Pinterest."
        );
    }

    // TC-03. Проверка наличия поля поиска
    @Test
    @DisplayName("TC-03 Поле поиска")
    void searchFieldIsVisible() {
        assertTrue(
                pinterest.searchInput().isDisplayed(),
                "Поле поиска не отображается."
        );
    }

    // TC-04. Проверка ввода поискового запроса
    @Test
    @DisplayName("TC-04 Ввод текста")
    void searchFieldAcceptsText() {
        String query = "интерьер";

        pinterest.searchInput().sendKeys(query);

        assertEquals(
                query,
                pinterest.searchInput().getAttribute("value"),
                "Текст не введён в поле поиска."
        );
    }

    // TC-05. Проверка появления окна авторизации после поиска
    @Test
    @DisplayName("TC-05 Поиск открывает авторизацию")
    void searchOpensResults() {
        pinterest.searchFor("minimalist room");

        assertTrue(
                pinterest.hasVisibleText("Добро пожаловать в Pinterest"),
                "После поиска не появилось окно авторизации."
        );
    }

    // TC-06. Проверка поля электронной почты
    @Test
    @DisplayName("TC-06 Поле электронной почты")
    void emailFieldIsVisible() {
        pinterest.searchFor("summer outfit");

        assertTrue(
                pinterest.hasVisibleInput("Адрес электронной почты"),
                "В окне авторизации не найдено поле электронной почты."
        );
    }

    // TC-07. Проверка поля пароля
    @Test
    @DisplayName("TC-07 Поле пароля")
    void passwordFieldIsVisible() {
        pinterest.searchFor("landscape photography");

        assertTrue(
                pinterest.hasVisibleInput("Пароль"),
                "В окне авторизации не найдено поле пароля."
        );
    }

    // TC-08. Проверка кнопки входа
    @Test
    @DisplayName("TC-08 Кнопка входа")
    void loginEntryIsAvailable() {
        pinterest.searchFor("interior design");

        assertTrue(
                pinterest.hasVisibleText("Войти"),
                "В окне авторизации не найдена кнопка входа."
        );
    }

    // TC-09. Проверка ссылки регистрации
    @Test
    @DisplayName("TC-09 Регистрация")
    void signUpEntryIsAvailable() {

        // На главной странице нажимаем кнопку «Войти»
        WebElement loginButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath(
                                "//*[self::button or self::a or @role='button']" +
                                        "[normalize-space(.)='Войти']"
                        )
                )
        );

        loginButton.click();

        // Ждём появления ссылки «Присоединяйтесь бесплатно»
        WebElement signUpLink = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath(
                                "//*[self::a or self::button or @role='button']" +
                                        "[contains(normalize-space(.), " +
                                        "'Присоединяйтесь бесплатно')]"
                        )
                )
        );

        assertTrue(
                signUpLink.isDisplayed(),
                "В окне авторизации не найдена ссылка регистрации."
        );
    }

    // TC-10. Проверка наличия ссылки Pinterest
    @Test
    @DisplayName("TC-10 Ссылка Pinterest")
    void pinterestLinkIsAvailable() {
        assertTrue(
                pinterest.hasPinterestLink(),
                "На странице не найдена ссылка Pinterest."
        );
    }
}
