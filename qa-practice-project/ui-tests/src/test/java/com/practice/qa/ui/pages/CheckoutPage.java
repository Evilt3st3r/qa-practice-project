package com.practice.qa.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page object for the Sauce Demo checkout flow.
 * Step one: https://www.saucedemo.com/checkout-step-one.html
 * Step two: https://www.saucedemo.com/checkout-step-two.html
 * Complete: https://www.saucedemo.com/checkout-complete.html
 *
 * Locators are provided. Implement each method body.
 */
public class CheckoutPage {

    // Step one — customer info form
    private static final By FIRST_NAME_INPUT = By.id("first-name");
    private static final By LAST_NAME_INPUT = By.id("last-name");
    private static final By POSTAL_CODE_INPUT = By.id("postal-code");
    private static final By CONTINUE_BUTTON = By.id("continue");

    // Step two — order summary
    private static final By FINISH_BUTTON = By.id("finish");

    // Confirmation page
    private static final By CONFIRMATION_HEADER = By.cssSelector(".complete-header");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /**
     * Fills the customer information form on checkout step one.
     *
     * @param firstName  customer first name
     * @param lastName   customer last name
     * @param postalCode customer postal code
     * @return this page (fluent)
     */
    public CheckoutPage fillCustomerInfo(String firstName, String lastName, String postalCode) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(FIRST_NAME_INPUT)).sendKeys(firstName);
        driver.findElement(LAST_NAME_INPUT).sendKeys(lastName);
        driver.findElement(POSTAL_CODE_INPUT).sendKeys(postalCode);
        return this;
    }

    /**
     * Clicks Continue on checkout step one to advance to the order summary.
     *
     * @return this page (fluent)
     */
    public CheckoutPage clickContinue() {
        driver.findElement(CONTINUE_BUTTON).click();
        return this;
    }

    /**
     * Clicks Finish on the order summary page to complete the order.
     *
     * @return this page (fluent)
     */
    public CheckoutPage clickFinish() {
        wait.until(ExpectedConditions.elementToBeClickable(FINISH_BUTTON)).click();
        return this;
    }

    /**
     * Returns the confirmation header text shown on the order complete page.
     * Expected value: "Thank you for your order!"
     *
     * @return confirmation header text
     */
    public String getConfirmationHeader() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(CONFIRMATION_HEADER)).getText();
    }
}
