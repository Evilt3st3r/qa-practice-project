package com.practice.qa.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page object for the Sauce Demo login screen.
 * URL: https://www.saucedemo.com
 *
 * Locators are provided. Implement each method body.
 */
public class LoginPage {

    private static final String LOGIN_URL = "https://www.saucedemo.com";

    private static final By USERNAME_INPUT = By.id("user-name");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-button");
    private static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /**
     * Navigates to the Sauce Demo login page.
     *
     * @return this page (fluent)
     */
    public LoginPage open() {
        driver.get(LOGIN_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_BUTTON));
        return this;
    }

    /**
     * Enters credentials and submits the login form.
     *
     * @param username the username (e.g. "standard_user")
     * @param password the password (e.g. "secret_sauce")
     * @return the InventoryPage shown after successful login
     */
    public InventoryPage loginAs(String username, String password) {
        driver.findElement(USERNAME_INPUT).sendKeys(username);
        driver.findElement(PASSWORD_INPUT).sendKeys(password);
        driver.findElement(LOGIN_BUTTON).click();
        return new InventoryPage(driver);
    }

    /**
     * Returns the error message text shown after a failed login attempt.
     *
     * @return error message string
     */
    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR_MESSAGE)).getText();
    }
}
