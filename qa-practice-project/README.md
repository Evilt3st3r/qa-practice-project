# QA Practice Project

A take-home exercise for QA engineer candidates. You will implement automated tests against live public applications using Java, Selenium WebDriver, REST-Assured, JUnit 5, and Gradle.

---

## Target Applications

| Module | Application | Purpose |
|---|---|---|
| `api-tests` | Restful Booker API (`restful-booker.herokuapp.com`) | REST API testing — booking lifecycle |
| `ui-tests` | Sauce Demo (`www.saucedemo.com`) | Browser UI testing — shopping flow |

---

## Prerequisites

- Java 21
- Chrome browser (latest)
- Git

No other setup is required. WebDriverManager downloads ChromeDriver automatically. Dependencies are resolved by Gradle.

---

## Repository Structure

```
qa-practice-project/
├── api-tests/                   # REST API tests
│   └── src/test/java/com/practice/qa/api/
│       ├── base/                # ApiTestBase — configures RestAssured base URI
│       ├── client/              # AuthClient, BookingClient — pre-built API clients
│       ├── dto/                 # Request/response DTOs — pre-built
│       └── tests/               # BookingLifecycleTest — YOUR implementation goes here
├── ui-tests/                    # Selenium UI tests
│   └── src/test/java/com/practice/qa/ui/
│       ├── base/                # TestBaseUI — manages WebDriver lifecycle
│       ├── pages/               # LoginPage, InventoryPage, CartPage, CheckoutPage — YOUR implementation goes here
│       └── tests/               # ShoppingFlowTest — YOUR implementation goes here
```

---

## What Is Pre-Built

The following is provided and should not be changed:

**API module:**
- `ApiTestBase` — configures RestAssured base URI and request/response logging
- `AuthClient` — wraps `POST /auth` to generate a token
- `BookingClient` — wraps `POST /booking`, `GET /booking/{id}`, `DELETE /booking/{id}`
- All DTOs — `BookingDto`, `BookingDatesDto`, `CreatedBookingDto`, `TokenRequestDto`, `TokenResponseDto`
- Allure configuration — `allure.properties`

**UI module:**
- `TestBaseUI` — initializes ChromeDriver before each test, quits it after each test
- Page object class structure and locators — `LoginPage`, `InventoryPage`, `CartPage`, `CheckoutPage`
- Allure configuration — `allure.properties`

---

## Your Tasks

### API Tests — `BookingLifecycleTest`

Target: `https://restful-booker.herokuapp.com`  
API docs: `https://restful-booker.herokuapp.com/apidoc`

Implement these three test methods. Each body currently throws `UnsupportedOperationException`.

| Test method | What to verify |
|---|---|
| `createBookingReturnsAssignedId` | `POST /booking` returns a positive booking ID and the fields match the request |
| `getBookingReturnsSavedDetails` | `GET /booking/{id}` returns the exact fields saved in a prior create call |
| `deleteBookingReturnsNotFoundOnSubsequentGet` | `DELETE /booking/{id}` succeeds (201); subsequent `GET` returns 404 |

Use `SoftAssertions` from AssertJ to collect assertion failures. Call `softly.assertAll()` at the end of each test.

Add `@Step` annotations (from Allure) to mark logical steps.

### UI Tests — Page Objects + `ShoppingFlowTest`

Target: `https://www.saucedemo.com`  
Credentials: username `standard_user`, password `secret_sauce`

**Step 1 — Implement page object methods.**

Each page object class has locators provided at the top. Implement the method bodies:

| Class | Methods to implement |
|---|---|
| `LoginPage` | `open()`, `loginAs(username, password)`, `getErrorMessage()` |
| `InventoryPage` | `getPageTitle()`, `getProductNames()`, `addFirstItemToCart()`, `getCartBadgeCount()`, `goToCart()` |
| `CartPage` | `getCartItemNames()`, `checkout()` |
| `CheckoutPage` | `fillCustomerInfo(...)`, `clickContinue()`, `clickFinish()`, `getConfirmationHeader()` |

**Step 2 — Implement test methods in `ShoppingFlowTest`.**

| Test method | What to verify |
|---|---|
| `loginWithValidCredentialsShowsInventory` | Logging in shows the Products inventory page |
| `addingItemToCartUpdatesBadgeCount` | Adding the first product increments the cart badge to 1 |
| `completeCheckoutShowsConfirmation` | Adding a product and completing checkout shows "Thank you for your order!" |

Use `SoftAssertions` for assertions. Add `@Step` annotations to mark steps in the Allure report.

---

## Running the Tests

```bash
# Build without running tests (verify your code compiles)
./gradlew clean build -x test

# Run API tests only
./gradlew :api-tests:test

# Run UI tests only
./gradlew :ui-tests:test

# Run all tests
./gradlew test

# Generate Allure report (after tests have run)
./gradlew :api-tests:allureReport
./gradlew :ui-tests:allureReport
```

Reports are generated in `{module}/build/reports/allure-report/`.

---

## Submitting Your Work

1. Fork this repository to your own GitHub account
2. Implement the required code on a branch named `candidate/{your-name}`
3. Open a pull request back to the `main` branch of your fork
4. In the PR description include:
   - A screenshot of the Allure report showing all tests passing
   - Any notes on decisions you made or issues you encountered

---

## Evaluation Criteria

Your submission will be assessed on four dimensions, weighted equally:

| Dimension | What we look for |
|---|---|
| **Coverage** | All six prescribed test methods implemented with no gaps |
| **Assertion quality** | Assertions check meaningful values (field content, status codes, page titles, confirmation text) — not just `isNotNull()` or `isTrue()` |
| **Code clarity** | Readable method and variable names, no dead code, consistent style, page objects used correctly |
| **Use of provided patterns** | AssertJ `SoftAssertions` used and `assertAll()` called, Allure `@Step` annotations present, page object methods return `this` or the next page as appropriate |

---

## Notes

- The Restful Booker database resets periodically. If a booking ID disappears between create and get, just re-run.
- The `DELETE /booking/{id}` endpoint returns `201 Created` on success (not 204).
- Sauce Demo's `secret_sauce` password is intentionally a known credential — it is the correct password for all test users on that site.
