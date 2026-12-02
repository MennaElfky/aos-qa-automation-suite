# Advantage Online Shopping: QA & Test Automation Suite

A QA project for the **Advantage Online Shopping (AOS)** demo store (https://www.advantageonlineshopping.com/#/). The repository holds the Selenium web automation suite

## Overview

- **Manual phase:** test-case sheets, bug reports and summaries per module (Login, Registration, Home, Shopping Cart, Checkout and Payment, Contact Us, End-to-End).
- **Automation phase:** a Java + Selenium + TestNG suite in `02-Web-Automation` with feature, integration and end-to-end tests (this is what the repo holds).
- **Reporting:** after every run the suite generates an HTML **Bug Report** (failed-test diagnostics) and TestNG's standard **summary report** (pass / fail / skip counts).

Latest full run: **84 passed, 8 failed, 0 skipped**. All 8 failures are confirmed site bugs, not test problems:

| Bug |
|---|
| Invalid email accepted (2 cases) |
| Alphabetic quantity accepted |
| Forgot-password flow broken (2 cases) |
| Facebook login shows an error |
| Duplicate email registration allowed |
| SafePay accepts a wrong password |

## Tech Stack

| Tool | Version |
|---|---|
| Java | 17 or newer (developed on JDK 26) |
| Selenium WebDriver | 4.25.0 |
| TestNG | 7.10.2 |
| Maven | 3.x |
| Browser | Google Chrome + matching ChromeDriver |

## Repository Structure

```
aos-qa-automation-suite/
├── .github/workflows/      CI workflows
└── 02-Web-Automation/      Selenium + TestNG module (this is the runnable one)
    ├── pom.xml
    ├── testng.xml          Suite definition (feature, integration, e2e)
    ├── config/             Environment properties
    ├── test-reports/       BugReport.html is written here
    ├── test-output/        TestNG summary reports are written here
    └── src/test/java/com/aos/web/
        ├── MainClass.java          Entry point
        ├── BugReportListener.java  Builds the Bug Report
        └── tests/
            ├── feature/      Register, Login, Home, ShoppingCart, CheckoutPayment, ContactUs
            ├── integration/  Register, Login, Home, Cart, Checkout, ContactUs
            └── e2e/          E2ETest
```

## Prerequisites

1. **JDK** 17 or newer, with `JAVA_HOME` set.
2. **Maven** (or the Maven support built into IntelliJ IDEA).
3. **Google Chrome** and a **ChromeDriver** that matches your Chrome version.
4. A stable internet connection. The tests run against the live AOS site, and a slow or dropping connection causes random failures.

### ChromeDriver path

The test classes set the driver path in code with `System.setProperty("webdriver.chrome.driver", ...)`. The current value is:

```
C:\chromedriver-win64\chromedriver.exe
```

Either place `chromedriver.exe` at that path, or change the path in each test class that sets it (ContactUsTest, ShoppingCartTest, CheckoutPaymentTest, ContactUsIntegration, CartIntegrationTest, E2ETest). Use "Find in Files" for `webdriver.chrome.driver` to find them all.

## Getting Started

```bash
git clone https://github.com/MennaElfky/aos-qa-automation-suite.git
cd aos-qa-automation-suite/02-Web-Automation
```

Open the repository in IntelliJ IDEA. If the module is not detected, right-click `02-Web-Automation/pom.xml` and choose **Add as Maven Project**, then wait for the dependencies to download.

> Keep only one copy of the project open at a time. Opening an old copy by mistake is the most common reason for confusing results.

## How to Run the Full Suite

The suite is started from `com.aos.web.MainClass`. It loads `testng.xml` and attaches the Bug Report listener.

**Important:** `testng.xml` is loaded by relative path, so the **Working directory must be the `02-Web-Automation` folder**.

In IntelliJ:

1. Right-click `MainClass` and choose **Run 'MainClass.main()'**. It will fail the first time with a "testng.xml not found" style error if the working directory is wrong.
2. Open **Run → Edit Configurations**, select `MainClass`.
3. Set **Working directory** to the full path of `02-Web-Automation`, for example `E:\path\to\aos-qa-automation-suite\02-Web-Automation`.
4. Click OK and run again.

Chrome windows will open and run the tests one after another. Steps include short pauses (`Thread.sleep`) so each action is visible. Do not close the browser or use the laptop's mouse while it runs.

## How to Run a Single Test Class

- **From IntelliJ:** open the class (for example `LoginTest`), click the green arrow next to the class name, and choose **Run**. To run one test method, click the arrow next to that method.
- **From the command line**, inside `02-Web-Automation`:

```bash
mvn test -Dtest=LoginTest
mvn test -Dtest=LoginTest#testCase1
```

Note: single-class runs through IntelliJ or Maven do not use `MainClass`, so they do not produce the custom Bug Report. Use `MainClass` for the full reports.

## Reports

### 1. Bug Report (HTML)
<img width="1600" height="651" alt="WhatsApp Image 2026-12-02 at 8 04 50 PM" src="https://github.com/user-attachments/assets/aeffc8d4-78ff-4b07-85ef-6cfc61f2b1bc" />

Generated automatically by `BugReportListener` at the end of every run started from `MainClass`.

- **Location:** `02-Web-Automation/test-reports/BugReport.html`
- **Open it:** double-click the file, or right-click it in IntelliJ and choose **Open in → Browser**.
- **Contents:**
  - every failed test as `Class.method`
  - the error type and assertion message
  - the time of failure and test duration
  - a separate section for skipped tests and setup problems
  - run environment (Java version and OS)
- The file is overwritten on every run. Copy it elsewhere if you want to keep a particular run.
- For the expected result and steps of each bug, see the matching manual bug report / test case sheet.

### 2. Summary Report (HTML)

<img width="1841" height="540" alt="image" src="https://github.com/user-attachments/assets/2bf74987-c6a6-4e97-b63d-a095075e7edf" />



TestNG's summary reports (total passed / failed / skipped per test group) are produced only when the default reporters are enabled. In IntelliJ: Run -> Edit Configurations -> your TestNG configuration -> Listeners tab -> check "Use default reporters". Without this checkbox the summary report is not generated.

- **Location:** `02-Web-Automation/test-output/`
- **Open:** `index.html` for the full navigable report, or `emailable-report.html` for a one-page summary you can share.

### 3. Contact Us reports

`ContactUsTest` also writes its own `.txt` report files during the run.

## How to Read the Results

| Result | Meaning |
|---|---|
| **Passed** | The site behaved as expected. |
| **Failed** | An assertion did not hold. Check the Bug Report: if the manual bug report matches, it is a real site bug. |
| **Skipped** | A setup step (`@BeforeClass` / `@BeforeMethod`) failed, so the test never ran. Usually a connection or timing problem. Re-run. |

## Troubleshooting

- **Working directory error / `testng.xml` not found:** set the Working directory to `02-Web-Automation` (see above).
- **Chrome opens but stays on a blank or white page:** the internet connection is slow or dropping. Switch network (for example a phone hotspot) and run again.
- **ChromeDriver version error:** update ChromeDriver so its major version matches your Chrome.
- **Many tests skipped:** usually a failed login or setup on a bad connection. Re-run before investigating.
- **Test accounts:** some integration tests log in with an AOS test account. Make sure the account exists on the site before running.

## CI

GitHub Actions workflows live in `.github/workflows/`. The web workflow only compiles the module (`-DskipTests`), so a green check means the code builds, not that the tests passed. Run the suite locally for real results.




## Team

DEPI graduation project, Group 1 (QA track). Team leader and repo owner: Menatallah Ehab Elfky.

| # | Member | Test classes |
|---|---|---|
| 1 | Mostafa Mohammed Mostafa | RegisterTest, RegisterIntegrationTest |
| 2 | Mostafa Mohamed Nabhan | LoginTest, LoginIntegrationTest |
| 3 | Ibrahim Moustafa Ibrahim | HomePageTest, HomeIntegrationTest |
| 4 | Mai Hemeda Soliman | ShoppingCartTest, CartIntegrationTest |
| 5 | Ahmed Ayman Moustafa | CheckoutPaymentTest, CheckoutIntegrationTest |
| 6 | Menatallah Ehab Elfky | ContactUsTest, MainClass, E2ETest |

Each member works on their own branch (for example `member4/cart`) and opens a pull request into `main`.
