# qa-practice-project

This repository is a candidate take-home exercise. It contains two Gradle sub-modules targeting public demo applications.

**API tests** (`com.practice.qa.api.tests.*` → module `api-tests`)
Test the Restful Booker REST API (`restful-booker.herokuapp.com`): booking lifecycle — create, retrieve, delete. These tests are stateless. Never add `@AfterEach` to API tests — there is nothing to clean up. Any cleanup in an API test is wrong.

**UI tests** (`com.practice.qa.ui.tests.*` → module `ui-tests`)
Test Sauce Demo (`www.saucedemo.com`) via Selenium WebDriver: login, inventory, cart, checkout. Always include `@AfterEach` teardown in UI test subclasses if the subclass manages additional state — `TestBaseUI` already handles WebDriver teardown, so subclasses only need `@AfterEach` when they introduce their own resources.

**Scaffolding test stubs:** always safe to do. Proceed.

**Scaffolding run commands:** this repo requires no environment setup beyond a browser and Java 21. Proceed directly.

---

## Prerequisites & Build

Confirm these are installed before proceeding:

- Java 21
- Gradle 8.14 (via wrapper — `./gradlew`)
- Chrome browser (latest)

If any are missing, stop. Do not scaffold run commands or attempt to build.

To build without running tests:
```
./gradlew clean build -x test
```

To verify compilation after any Java change:
```
./gradlew compileTestJava
```

---

## Running Tests

```bash
# Run API tests only
./gradlew :api-tests:test

# Run UI tests only
./gradlew :ui-tests:test

# Run all tests
./gradlew test

# Run a single test class
./gradlew :api-tests:test --tests "com.practice.qa.api.tests.BookingLifecycleTest"
./gradlew :ui-tests:test --tests "com.practice.qa.ui.tests.ShoppingFlowTest"

# Generate Allure report (after tests have run)
./gradlew :api-tests:allureReport
./gradlew :ui-tests:allureReport
```

Allure reports output to `{module}/build/reports/allure-report/`.

---

## Verification

**IMPORTANT:** After any Java code change, confirm compilation succeeds before marking work done:
```
./gradlew compileTestJava
```

---

## Module Structure

### api-tests

```
api-tests/src/test/java/com/practice/qa/api/
├── base/       ApiTestBase          — sets RestAssured baseURI, logging filters
├── client/     AuthClient           — POST /auth → token
│               BookingClient        — POST /booking, GET /booking/{id}, DELETE /booking/{id}
├── dto/        BookingDto           — request body (Lombok @Builder + @Data)
│               BookingDatesDto      — nested checkin/checkout dates
│               CreatedBookingDto    — response with bookingid + booking
│               TokenRequestDto      — auth request body
│               TokenResponseDto     — auth response body
└── tests/      BookingLifecycleTest — test class (candidate implements this)
```

### ui-tests

```
ui-tests/src/test/java/com/practice/qa/ui/
├── base/       TestBaseUI           — ChromeDriver init (@BeforeEach) and quit (@AfterEach)
├── pages/      LoginPage            — https://www.saucedemo.com
│               InventoryPage        — /inventory.html
│               CartPage             — /cart.html
│               CheckoutPage         — /checkout-step-one.html → step-two → complete
└── tests/      ShoppingFlowTest     — test class (candidate implements this)
```

---

## Test Patterns

### API tests — `BookingLifecycleTest`

Extends `ApiTestBase`. Instantiate clients in `@BeforeEach`. Use `SoftAssertions` and call `softly.assertAll()` at the end of every test method. Mark logical steps with `@Step`.

```java
public class BookingLifecycleTest extends ApiTestBase {

    private AuthClient authClient;
    private BookingClient bookingClient;
    private SoftAssertions softly;

    @BeforeEach
    void setUp() {
        authClient = new AuthClient();
        bookingClient = new BookingClient();
        softly = new SoftAssertions();
    }

    @Test
    @Description("POST /booking creates a new booking and returns the assigned ID")
    void createBookingReturnsAssignedId() {
        BookingDto booking = BookingDto.builder()
            .firstname("James")
            .lastname("Brown")
            .totalprice(150)
            .depositpaid(true)
            .bookingdates(BookingDatesDto.builder()
                .checkin("2025-09-01")
                .checkout("2025-09-05")
                .build())
            .additionalneeds("Breakfast")
            .build();

        CreatedBookingDto created = bookingClient.createBooking(booking);

        softly.assertThat(created.getBookingid()).isPositive();
        softly.assertThat(created.getBooking().getFirstname()).isEqualTo("James");
        softly.assertAll();
    }
}
```

**Key facts:**
- `DELETE /booking/{id}` returns **201 Created** on success (not 204)
- `DELETE /booking/{id}` without a valid token returns **403 Forbidden**
- RestAssured `Accept` header must be `"application/json"` (plain string) — the `ContentType.JSON` enum expands to a multi-value header that this server rejects with 418
- The Restful Booker database resets periodically — do not depend on pre-existing booking IDs

### UI tests — `ShoppingFlowTest`

Extends `TestBaseUI`. Call `getDriver()` to get the active WebDriver. Page objects use a fluent interface — methods return `this` or the next page. Use `SoftAssertions` and call `softly.assertAll()` at the end of every test method. Mark logical steps with `@Step`.

```java
public class ShoppingFlowTest extends TestBaseUI {

    private static final String USERNAME = "standard_user";
    private static final String PASSWORD = "secret_sauce";

    @Test
    @Description("Valid credentials log the user in and the inventory page is displayed")
    void loginWithValidCredentialsShowsInventory() {
        InventoryPage inventory = new LoginPage(getDriver())
            .open()
            .loginAs(USERNAME, PASSWORD);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(inventory.getPageTitle()).isEqualTo("Products");
        softly.assertAll();
    }
}
```

**Key facts:**
- `TestBaseUI` initialises and tears down ChromeDriver automatically — do not manage WebDriver in test classes
- `locked_out_user` is a blocked account — login fails with "Epic sadface: Sorry, this user has been locked out."
- Page object `loginAs()` returns an `InventoryPage` regardless of login outcome — always assert page state after login, not just that the call completed
- Chrome password manager popups are suppressed in `TestBaseUI` — no action needed

---

## Intentionally Failing Tests

Two tests in this repo are **designed to fail** as learning exercises. Do not fix them unless explicitly asked.

| Test | Module | Why it fails |
|---|---|---|
| `deleteBookingWithoutTokenIsRejected` | `api-tests` | Sends DELETE with no token, asserts 201 — actual response is 403 |
| `lockedOutUserCanLogin` | `ui-tests` | Logs in as `locked_out_user`, asserts no error — actual response has error message |

Each failing test has a `// Fix:` comment in the code explaining the correct implementation.

---

## Guardrails

**Never add `@AfterEach` to API test classes.**
API tests are stateless. The Restful Booker API resets its own data — there is nothing to clean up in the test class.

**Never hardcode credentials in test code.**
Use the constants defined at the top of the test class (`USERNAME`, `PASSWORD`). If new credentials are needed, define them as constants — never inline strings in test method bodies.

**Accept header must be the plain string `"application/json"` in RestAssured calls.**
Do not use `ContentType.JSON` as the `accept()` value — that enum expands to a multi-value Accept header that Restful Booker rejects with `418 I'm a Teapot`.

**Page objects must not contain assertions.**
Assertions belong in test classes. Page objects return state (text, booleans, counts) for the test to assert against.

**When a pattern isn't covered here — do not invent.**
Add a `// TODO: pattern not found — verify before implementing` comment and flag it. Do not guess.

**Commit messages must use present tense.**
Write "Add checkout test" not "Added checkout test". Subject line up to 70 characters. Body lines up to 72 characters.

---

## Context Management

Context is your most important resource. Proactively use subagents (Agent tool) to keep exploration and verbose operations out of the main conversation.

**Default to spawning agents for:**
- Codebase exploration (reading 3+ files to answer a question)
- Investigating how a page or API endpoint behaves
- Any task where only the summary matters

**Stay in main context for:**
- Direct file edits the user requested
- Short targeted reads (1–2 files)
- Conversations requiring back-and-forth
