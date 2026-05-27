package com.practice.qa.ui.tests;

import com.practice.qa.ui.base.TestBaseUI;
import com.practice.qa.ui.pages.CartPage;
import com.practice.qa.ui.pages.CheckoutPage;
import com.practice.qa.ui.pages.InventoryPage;
import com.practice.qa.ui.pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * End-to-end UI tests for the Sauce Demo shopping flow.
 *
 * Provided:
 *   - {@link TestBaseUI}      — initialises and tears down ChromeDriver automatically
 *   - {@link LoginPage}       — login form (locators provided, methods stubbed)
 *   - {@link InventoryPage}   — product listing (locators provided, methods stubbed)
 *   - {@link CartPage}        — shopping cart (locators provided, methods stubbed)
 *   - {@link CheckoutPage}    — checkout flow (locators provided, methods stubbed)
 *   - {@link SoftAssertions}  — collect all assertion failures before reporting
 *   - getDriver()             — inherited from TestBaseUI, returns the active WebDriver
 *
 * Credentials: username "standard_user", password "secret_sauce"
 * Target: https://www.saucedemo.com
 *
 * Your task:
 *   1. Implement the page object methods in LoginPage, InventoryPage, CartPage, CheckoutPage.
 *   2. Implement the three test methods below.
 *   3. Each method body currently throws UnsupportedOperationException — replace with real logic.
 *
 * Allure:
 *   Each test has a @Description annotation. Add @Step annotations inside your
 *   implementation to mark logical steps in the Allure report.
 */
public class ShoppingFlowTest extends TestBaseUI {

    private static final String USERNAME = "standard_user";
    private static final String PASSWORD = "secret_sauce";

    @Test
    @Description("Valid credentials log the user in and the product inventory page is displayed")
    void loginWithValidCredentialsShowsInventory() {
        InventoryPage inventory = login();

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(inventory.getPageTitle())
            .as("page title should be 'Products' after login")
            .isEqualTo("Products");
        softly.assertAll();
    }

    @Test
    @Description("Adding the first product to the cart increments the cart badge to 1")
    void addingItemToCartUpdatesBadgeCount() {
        InventoryPage inventory = login();
        addFirstItem(inventory);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(inventory.getCartBadgeCount())
            .as("cart badge should show 1 after adding one item")
            .isEqualTo(1);
        softly.assertAll();
    }

    @Test
    @Description("Adding a product and completing checkout shows the order confirmation message")
    void completeCheckoutShowsConfirmation() {
        InventoryPage inventory = login();
        List<String> productNames = inventory.getProductNames();
        String firstProductName = productNames.get(0);

        addFirstItem(inventory);

        CartPage cart = goToCart(inventory);
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(cart.getCartItemNames())
            .as("cart should contain the item that was added")
            .contains(firstProductName);

        String confirmation = checkout(cart);
        softly.assertThat(confirmation)
            .as("confirmation header should thank the user for their order")
            .isEqualTo("Thank you for your order!");
        softly.assertAll();
    }

    @Test
    @Description("Locked-out user login should succeed and show the inventory page — THIS TEST IS EXPECTED TO FAIL")
    void lockedOutUserCanLogin() {
        // BUG: "locked_out_user" is blocked by the application and never reaches the inventory page.
        // loginAs() returns an InventoryPage but the driver is still on the login screen showing an error.
        // The assertion below fails because the page title element does not exist on the login page.
        // Fix: use a valid username such as "standard_user".
        LoginPage loginPage = new LoginPage(getDriver()).open();
        loginPage.loginAs("locked_out_user", PASSWORD);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(loginPage.getErrorMessage())
            .as("locked_out_user should not see an error — but they do")
            .isEmpty();
        softly.assertAll();
    }

    @Step("Open login page and sign in as {USERNAME}")
    private InventoryPage login() {
        return new LoginPage(getDriver())
            .open()
            .loginAs(USERNAME, PASSWORD);
    }

    @Step("Add first item to cart")
    private InventoryPage addFirstItem(InventoryPage inventory) {
        return inventory.addFirstItemToCart();
    }

    @Step("Navigate to cart")
    private CartPage goToCart(InventoryPage inventory) {
        return inventory.goToCart();
    }

    @Step("Complete checkout with test customer info")
    private String checkout(CartPage cart) {
        return cart.checkout()
            .fillCustomerInfo("Alice", "Smith", "10001")
            .clickContinue()
            .clickFinish()
            .getConfirmationHeader();
    }
}
