package com.practice.qa.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page object for the Sauce Demo product inventory page.
 * Reached after successful login.
 *
 * Locators are provided. Implement each method body.
 */
public class InventoryPage {

    private static final By PAGE_TITLE = By.cssSelector(".title");
    private static final By INVENTORY_ITEMS = By.cssSelector(".inventory_item");
    private static final By ITEM_NAME = By.cssSelector(".inventory_item_name");
    private static final By ADD_TO_CART_BUTTON = By.cssSelector("button[data-test^='add-to-cart']");
    private static final By CART_BADGE = By.cssSelector(".shopping_cart_badge");
    private static final By CART_LINK = By.cssSelector(".shopping_cart_link");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public InventoryPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /**
     * Returns the page title text ("Products").
     *
     * @return page title string
     */
    public String getPageTitle() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)).getText();
    }

    /**
     * Returns the names of all products listed on the inventory page.
     *
     * @return list of product name strings
     */
    public List<String> getProductNames() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(INVENTORY_ITEMS));
        return driver.findElements(ITEM_NAME).stream()
            .map(WebElement::getText)
            .toList();
    }

    /**
     * Adds the first product in the list to the cart.
     *
     * @return this page (fluent)
     */
    public InventoryPage addFirstItemToCart() {
        wait.until(ExpectedConditions.elementToBeClickable(ADD_TO_CART_BUTTON)).click();
        return this;
    }

    /**
     * Returns the cart badge count as an integer.
     * The badge is only visible when items are in the cart.
     *
     * @return number of items shown on the cart badge
     */
    public int getCartBadgeCount() {
        return Integer.parseInt(
            wait.until(ExpectedConditions.visibilityOfElementLocated(CART_BADGE)).getText()
        );
    }

    /**
     * Navigates to the cart page.
     *
     * @return the CartPage
     */
    public CartPage goToCart() {
        driver.findElement(CART_LINK).click();
        return new CartPage(driver);
    }
}
