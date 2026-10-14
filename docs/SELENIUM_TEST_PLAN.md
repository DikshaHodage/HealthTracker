# Task 10: Selenium Test Plan

## Critical User Journeys

### Journey 1: Dashboard Load and Display
**Objective:** Verify the dashboard page loads correctly with all elements.
- Navigate to homepage
- Verify page title is "Healthy Habit Tracker - Dashboard"
- Verify navigation bar is present
- Verify summary cards are displayed

### Journey 2: Create a New Habit
**Objective:** Verify a user can create a new habit end-to-end.
- Navigate to "Add Habit" page
- Fill in habit name, description, category, frequency, target count
- Submit the form
- Verify redirect to dashboard
- Verify new habit appears in the table

### Journey 3: Search for a Habit
**Objective:** Verify search functionality works correctly.
- Create a habit with a known name
- Use the search bar to search for it
- Verify search results contain the expected habit
- Verify non-matching habits are excluded

### Journey 4: View Alerts Page
**Objective:** Verify alerts page shows behind-schedule habits.
- Navigate to Alerts page
- Verify page loads without errors
- Verify habits with progress < target are listed (if any)

### Journey 5: Navigation Flow
**Objective:** Verify all navigation links work correctly.
- Click "Add Habit" link - verify navigation
- Click "Dashboard" link - verify navigation
- Click "Alerts" link - verify navigation

## Test Configuration
- **Browser:** Chrome (headless mode for CI)
- **Driver Management:** WebDriverManager (auto-downloads ChromeDriver)
- **Framework:** JUnit 5 + Selenium WebDriver
- **Execution:** Maven Failsafe Plugin (integration-test phase)

## Screenshot Mechanism
On test failure, a screenshot is captured and saved to `target/screenshots/` directory with the test method name as filename.

## Test Location
`src/test/java/com/habittracker/selenium/DashboardSeleniumTest.java`

## Running Tests
```bash
# Run Selenium tests only
mvn verify -Dit.test=DashboardSeleniumTest

# Run all integration tests
mvn verify
```
