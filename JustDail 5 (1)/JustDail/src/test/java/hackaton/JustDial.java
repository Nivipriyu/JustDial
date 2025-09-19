package hackaton;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
 
import org.apache.commons.io.FileUtils;
public class JustDial {
    public static WebDriver driver;
    public static WebDriverWait wait;
    private static ExtentReports extent;
    private ExtentTest test;
    // Page Objects
    private JustDailHome homePage;
    private CarWashSearchResultsPage searchResultsPage;
 
    // Data to be shared between test methods
    private List<Map<String, Object>> foundServices;
    private List<String> gymSubMenus;
    // Static block to initialize Extent Reports once
    static {
        ExtentSparkReporter reporter = new ExtentSparkReporter("JustDialExtentReport.html");
        reporter.config().setReportName("JustDial Automation Results");
        reporter.config().setDocumentTitle("JustDial Automation Report");
        reporter.config().setTheme(Theme.DARK);
        extent = new ExtentReports();
        extent.attachReporter(reporter);
        extent.setSystemInfo("Tester", "Automation User");
        extent.setSystemInfo("Application", "JustDial Website");
    }
    @BeforeClass
    public void setup() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter the browser you want to use (chrome/edge):");
        String browserName = scanner.nextLine();
        scanner.close(); // Close the scanner to prevent resource leaks
 
        System.out.println("Initializing the WebDriver for " + browserName);
        DriverInitialise.launchBrowser(browserName);
        driver = DriverInitialise.driver;
 
        if (driver == null) {
            Assert.fail("Driver not initialized.");
        }
        driver.manage().window().maximize();
        driver.manage().deleteAllCookies();
        wait = new WebDriverWait(driver, Duration.ofSeconds(3));
        // Initialize Page Objects
        homePage = new JustDailHome(driver);
        searchResultsPage = new CarWashSearchResultsPage(driver);
        System.out.println("---------------------------------------------");
        System.out.println("Driver initialized and settings applied.");
    }
    @Test(priority = 1)
    public void test_NavigateAndSearchForCarWash() {
        test = extent.createTest("1. Navigate and Search for Car Washing Services");
        test.log(Status.INFO, "Starting the navigation and search test case.");
        try {
            // Step 1: Navigate to the homepage
            homePage.navigateTo("https://dir.indiamart.com/");
            test.log(Status.PASS, "Navigated to JustDial/IndiaMart homepage.");
            System.out.println("Navigated to IndiaMart.");
            takeScreenshot("HomePage");
            test.addScreenCaptureFromPath("./screenshots/HomePage.png");
            // Step 2: Search for "Car washing services"
            homePage.enterSearchTerm("Car washing services");
            takeScreenshot("CarWashSearchInput");
            test.addScreenCaptureFromPath("./screenshots/CarWashSearchInput.png");
            homePage.performSearch();
            test.log(Status.PASS, "Searched for 'Car washing services'.");
            System.out.println("Search results page loaded successfully.");
        } catch (Exception e) {
            test.log(Status.FAIL, "An error occurred during navigation or search: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("Test failed due to an exception: " + e.getMessage());
        }
    }
    @Test(priority = 2, dependsOnMethods = {"test_NavigateAndSearchForCarWash"})
    public void test_ExtractCarWashData() {
        test = extent.createTest("2. Extract and Print Car Wash Services");
        test.log(Status.INFO, "Starting the data extraction test case.");
        try {
            // Step 3: Extract top 5 car washing services with specific criteria
            foundServices = searchResultsPage.getCarWashServiceData();
            test.log(Status.PASS, "Successfully extracted " + foundServices.size() + " car washing services.");
            System.out.println("---------------------------------------------");
            System.out.println("Printing the top " + foundServices.size() + " service providers:");
            for (Map<String, Object> service : foundServices) {
                System.out.println("Name: " + service.get("name") + ", Rating: " + service.get("rating") + ", Votes: " + service.get("votes"));
            }
            takeScreenshot("CarWashSearchResults");
            test.addScreenCaptureFromPath("./screenshots/CarWashSearchResults.png");
        } catch (Exception e) {
            test.log(Status.FAIL, "An error occurred during data extraction: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("Test failed due to an exception: " + e.getMessage());
        }
    }
    @Test(priority = 3, dependsOnMethods = {"test_ExtractCarWashData"})
    public void test_SearchAndExtractGymSubMenus() {
        test = extent.createTest("3. Search and Extract Gym Sub-menus");
        test.log(Status.INFO, "Starting the gym sub-menu extraction test case.");
        try {
            // Step 4: Search for "Gym" and extract sub-menus
            homePage.enterSearchTerm("Gym");
            homePage.performSearch();
            test.log(Status.PASS, "Searched for 'Gym'.");
            System.out.println("Searching results for the Gym sub Menus");
            gymSubMenus = searchResultsPage.getGymSubMenus();
            test.log(Status.PASS, "Found " + gymSubMenus.size() + " Gym sub-menus.");
            System.out.println("---------------------------------------------");
            System.out.println("Found the submenus of the Gym with size: " + gymSubMenus.size());
            for (String menu : gymSubMenus) {
                System.out.println(menu);
            }
            takeScreenshot("GymSubMenus");
            test.addScreenCaptureFromPath("./screenshots/GymSubMenus.png");
            // Step 5: Write data to Excel
            ExcelWriter.writeSectionsToExcel(foundServices, gymSubMenus, "outputExcel.xlsx");
            test.log(Status.PASS, "Data written to Excel successfully.");
            System.out.println("---------------------------------------------");
            System.out.println("Data extraction and Excel writing are complete.");
        } catch (Exception e) {
            test.log(Status.FAIL, "An error occurred during the gym sub-menu extraction or Excel writing: " + e.getMessage());
            e.printStackTrace();
            Assert.fail("Test failed due to an exception: " + e.getMessage());
        }
    }
    @AfterClass
    public void teardown() {
        if (driver != null) {
            DriverInitialise.closeBrowser();
            System.out.println("---------------------------------------------");
            System.out.println("Browser has been closed.");
        }
        extent.flush(); 
        System.out.println("---------------------------------------------");
        System.out.println("Extent report generated successfully.");
    }
    public void takeScreenshot(String fileName) {
        try {
            File screenshotDir = new File("./screenshots");
            if (!screenshotDir.exists()) {
                screenshotDir.mkdirs();
            }
            File screenshotFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(screenshotFile, new File("./screenshots/" + fileName + ".png"));
            System.out.println("Screenshot saved: ./screenshots/" + fileName + ".png");
            System.out.println("---------------------------------------------");
        } catch (IOException e) {
            System.err.println("Failed to save screenshot: " + e.getMessage());
            e.printStackTrace();
        }
    }
}