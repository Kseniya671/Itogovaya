
package pages;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.WebDriverWait;

public class PinterestPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public PinterestPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void openHome() {
        driver.get("https://ru.pinterest.com/");

        try {
            new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(d -> "complete".equals(
                            ((JavascriptExecutor) d)
                                    .executeScript("return document.readyState")
                    ));
        } catch (Exception e) {
            System.out.println("Страница загружается дольше обычного.");
        }

        closeCookiePopup();
    }

    private void closeCookiePopup() {
        System.out.println("Проверяем окно cookie...");

        try {
            new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(d -> {
                        List<WebElement> buttons = d.findElements(
                                By.cssSelector("button, [role='button']")
                        );

                        for (WebElement button : buttons) {
                            if (!button.isDisplayed() || !button.isEnabled()) {
                                continue;
                            }

                            String text = button.getText()
                                    .toLowerCase(Locale.ROOT).trim();

                            String ariaLabel = button.getAttribute("aria-label");

                            if (ariaLabel == null) {
                                ariaLabel = "";
                            }

                            ariaLabel = ariaLabel.toLowerCase(Locale.ROOT);

                            boolean cookieButton =
                                    text.contains("принять все") ||
                                            text.contains("отклонить") ||
                                            text.contains("разрешить все") ||
                                            text.contains("accept all") ||
                                            text.contains("reject") ||
                                            text.contains("allow all") ||
                                            ariaLabel.contains("accept all") ||
                                            ariaLabel.contains("reject");

                            if (cookieButton) {
                                try {
                                    button.click();
                                } catch (Exception e) {
                                    ((JavascriptExecutor) d).executeScript(
                                            "arguments[0].click();", button
                                    );
                                }

                                System.out.println(
                                        "Нажата кнопка cookie: " + text
                                );

                                return true;
                            }
                        }

                        return false;
                    });

        } catch (Exception e) {
            System.out.println(
                    "Кнопка cookie не найдена. Продолжаем тест."
            );
        }
    }

    public WebElement searchInput() {
        return wait.until(d -> {
            List<WebElement> elements = d.findElements(
                    By.cssSelector(
                            "input[data-test-id='search-box-input'], " +
                                    "input[name='searchBoxInput'], " +
                                    "input[aria-label], " +
                                    "input[placeholder], " +
                                    "[role='combobox']"
                    )
            );

            for (WebElement element : elements) {
                if (element.isDisplayed() && element.isEnabled()) {
                    return element;
                }
            }

            return null;
        });
    }

    public void searchFor(String query) {
        WebElement search = searchInput();

        search.clear();
        search.sendKeys(query);
        search.sendKeys(Keys.ENTER);
    }

    public boolean hasVisibleText(String text) {
        try {
            return wait.until(d -> {
                List<WebElement> elements = d.findElements(
                        By.cssSelector(
                                "a, button, [role='button'], " +
                                        "h1, h2, h3, span, div"
                        )
                );

                for (WebElement element : elements) {
                    if (!element.isDisplayed()) {
                        continue;
                    }

                    String actualText = element.getText();

                    if (actualText != null &&
                            actualText.toLowerCase(Locale.ROOT)
                                    .contains(text.toLowerCase(Locale.ROOT))) {
                        return true;
                    }
                }

                return false;
            });

        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasVisibleInput(String expectedText) {
        try {
            return wait.until(d -> {
                List<WebElement> elements = d.findElements(
                        By.cssSelector("input")
                );

                for (WebElement element : elements) {
                    if (!element.isDisplayed()) {
                        continue;
                    }

                    String placeholder = element.getAttribute("placeholder");
                    String ariaLabel = element.getAttribute("aria-label");
                    String name = element.getAttribute("name");
                    String type = element.getAttribute("type");

                    placeholder = normalize(placeholder);
                    ariaLabel = normalize(ariaLabel);
                    name = normalize(name);
                    type = normalize(type);

                    String expected = normalize(expectedText);

                    boolean matches =
                            placeholder.contains(expected) ||
                                    ariaLabel.contains(expected) ||
                                    name.contains(expected);

                    if (expected.equals("пароль")) {
                        matches = matches || type.equals("password");
                    }

                    if (expected.equals("адрес электронной почты")) {
                        matches = matches ||
                                type.equals("email") ||
                                name.contains("email") ||
                                ariaLabel.contains("email") ||
                                placeholder.contains("email");
                    }

                    if (matches) {
                        return true;
                    }
                }

                return false;
            });

        } catch (Exception e) {
            return false;
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }

        return value.trim().toLowerCase(Locale.ROOT);
    }

    public boolean hasPinterestLink() {
        List<WebElement> links = driver.findElements(
                By.cssSelector("a[href*='pinterest.com']")
        );

        for (WebElement link : links) {
            if (link.isDisplayed()) {
                return true;
            }
        }

        return false;
    }
}
