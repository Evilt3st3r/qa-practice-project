package com.practice.qa.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page object for the Sauce Demo cart page.
 * URL: https://www.saucedemo.com/cart.html
 *
 * Locators are provided. Implement each method body.
 */
public class CartPage {

    private static final By PAGE_TITLE = By.cssSelector(".title");
    private static final By CART_ITEMS = By.cssSelector(".cart_item");
    private static final By CART_ITEM_NAME = By.cssSelector(".inventory_item_name");
    private static final By CHECKOUT_BUTTON = By.id("checkout");
    private static final By CONTINUE_SHOPPING_BUTTON = By.id("continue-shopping");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /**
     * Returns the names of all items currently in the cart.
     *
     * @return list of cart item name strings
     */
    public List<String> getCartItemNames() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(CART_ITEMS));
        return driver.findElements(CART_ITEM_NAME).stream()
            .map(WebElement::getText)
            .toList();
    }

    /**
     * Clicks the Checkout button to begin checkout.
     *
     * @return the CheckoutPage
     */
    public CheckoutPage checkout() {
        wait.until(ExpectedConditions.elementToBeClickable(CHECKOUT_BUTTON)).click();
        return new CheckoutPage(driver);
    }
}
