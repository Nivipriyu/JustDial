//justdialhome:
package hackaton;
 
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
 
import java.time.Duration;
 
/**
* Page Object Model for the Indiamart/JustDial Home Page.
* This class contains all locators and methods for the landing page.
*/
public class JustDailHome {
 
    private WebDriver driver;
    private WebDriverWait wait;
 
    // Locators for elements on the home page
    private final By SEARCH_BOX = By.id("search_string");
    private final By POPUP_CLOSE_BUTTON = By.xpath("/html/body/div/div/div/div[4]/div[2]/div[6]/div/div[2]/div/div[1]/div[2]/div[1]");
    private final By POPUP_CONTAINER = By.xpath("/html/body/div/div/div/div[4]/div[2]/div[6]/div/div[2]/div/div[1]");
 
    public JustDailHome(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(3));
    }
 
    /**
     * Handles the dynamic pop-up that may appear on the page.
     */
    public void handlsePopUp() {
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(POPUP_CONTAINER));
            WebElement closeButton = wait.until(ExpectedConditions.elementToBeClickable(POPUP_CLOSE_BUTTON));
            highlightElement(closeButton);
            closeButton.click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(POPUP_CONTAINER));
            System.out.println("Pop-up handled and closed.");
        } catch (Exception e) {
            // No pop-up was found, so we do nothing.
        }
    }
 
    /**
     * Navigates to the specified URL.
     * @param url The URL to navigate to.
     */
    public void navigateTo(String url) {
        driver.get(url);
    }
 
    /**
     * Enters a search term into the search box.
     * @param searchTerm The string to search for.
     */
    public void enterSearchTerm(String searchTerm) {
        WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_BOX));
        highlightElement(searchBox);
        searchBox.clear();
        searchBox.sendKeys(searchTerm);
    }
 
    /**
     * Clicks the Enter key to perform the search.
     */
    public void performSearch() {
        WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_BOX));
        highlightElement(searchBox);
        searchBox.sendKeys(Keys.ENTER);
    }
    
    /**
     * Highlights a WebElement with a red border and pink background.
     * @param element The WebElement to highlight.
     */
    public void highlightElement(WebElement element) {
        if (driver instanceof JavascriptExecutor) {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].style.border='4px solid purple'; arguments[0].style.background='pink'", element);
            try {
                Thread.sleep(500); // Wait for half a second to make the highlight visible
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            js.executeScript("arguments[0].style.border=''; arguments[0].style.background=''", element);
        }
    }
}
 