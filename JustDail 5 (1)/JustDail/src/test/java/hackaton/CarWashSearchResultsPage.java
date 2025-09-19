//carwash:
package hackaton;
 
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
 
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.LinkedHashSet;
 
/**
* Page Object Model for the Car Washing and Gym Search Results Page.
* This class contains all locators and methods for extracting data from the results.
*/
public class CarWashSearchResultsPage {
 
    private WebDriver driver;
    private WebDriverWait wait;
 
    // Locators for elements on the search results page
    private final By SUPPLIER_INFO_DIV = By.cssSelector(".supplierInfoDiv");
    private final By SUPPLIER_NAME = By.cssSelector(".cardlinks.elps.elps1");
    private final By RATING_STAR = By.cssSelector(".bo.color");
    private final By VOTES_COUNT = By.cssSelector("span.color");
    private final By GYM_SUBMENU_LIST = By.xpath("(//*[@class='ulList'])[2]");
    private final By GYM_SUBMENU_TEXT = By.className("sidebarText");
    private final By POPUP_CONTAINER = By.xpath("/html/body/div/div/div/div[4]/div[2]/div[6]/div/div[2]/div/div[1]");
    private final By POPUP_CLOSE_BUTTON = By.xpath("/html/body/div/div/div/div[4]/div[2]/div[6]/div/div[2]/div/div[1]/div[2]/div[1]");
 
    public CarWashSearchResultsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(3));
    }
 
    /**
     * Handles the dynamic pop-up that may appear on the page.
     */
    public void handlePopUp() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(POPUP_CONTAINER));
            WebElement closeButton = wait.until(ExpectedConditions.elementToBeClickable(POPUP_CLOSE_BUTTON));
            highlightElement(closeButton);
            closeButton.click();
            wait.until(ExpectedConditions.invisibilityOfElementLocated(POPUP_CONTAINER));
            System.out.println("Pop-up handled and closed.");
        } catch (Exception e) {
            System.out.println("No pop-up was found, continuing.");
        }
    }
 
    /**
     * Extracts and filters car washing service names based on rating and vote count.
     */
    public List<Map<String, Object>> getCarWashServiceData() {
        wait.until(ExpectedConditions.presenceOfElementLocated(SUPPLIER_INFO_DIV));
        handlePopUp();
 
        Set<String> processedNames = new LinkedHashSet<>();
        List<Map<String, Object>> foundServices = new ArrayList<>();
        int previousSize = 0;
        int noGrowthCounter = 0;
 
        while (foundServices.size() < 5 && noGrowthCounter < 5) {
            List<WebElement> serviceProviders = driver.findElements(SUPPLIER_INFO_DIV);
            if (serviceProviders.size() == previousSize) {
                noGrowthCounter++;
            } else {
                noGrowthCounter = 0;
            }
            previousSize = serviceProviders.size();
 
            for (WebElement providerContainer : serviceProviders) {
                if (foundServices.size() >= 5) break;
                try {
                    String serviceProviderName = providerContainer.findElement(SUPPLIER_NAME).getText().trim();
                    if (!processedNames.contains(serviceProviderName) && !serviceProviderName.isEmpty()) {
                        String serviceRating = providerContainer.findElement(RATING_STAR).getText();
                        double ratingValue = Double.parseDouble(serviceRating);
                        String votesText = providerContainer.findElement(VOTES_COUNT).getText().replaceAll("[^0-9]", "");
                        int customerVotes = Integer.parseInt(votesText);
 
                        if (ratingValue >= 4.0 && customerVotes > 20) {
                            highlightElement(providerContainer);
                            Map<String, Object> serviceData = new LinkedHashMap<>();
                            serviceData.put("name", serviceProviderName);
                            serviceData.put("rating", ratingValue);
                            serviceData.put("votes", customerVotes);
                            foundServices.add(serviceData);
                            processedNames.add(serviceProviderName);
                        }
                    }
                } catch (NoSuchElementException | NumberFormatException | StaleElementReferenceException e) {
                    continue;
                }
            }
 
            if (foundServices.size() < 5) {
                ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
                wait.until(ExpectedConditions.presenceOfElementLocated(SUPPLIER_INFO_DIV));
                handlePopUp();
            }
        }
        return foundServices;
    }
 
    /**
     * Extracts the sub-menu items for "Gym".
     * @return A list of Gym sub-menu item names.
     */
    public List<String> getGymSubMenus() {
        handlePopUp();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.className("showingresults")));
 
        WebElement secondUlList = wait.until(ExpectedConditions.presenceOfElementLocated(GYM_SUBMENU_LIST));
        
        List<WebElement> gymSubMenuElements = secondUlList.findElements(GYM_SUBMENU_TEXT);
        
        List<String> gymSubMenus = new ArrayList<>();
        for (WebElement element : gymSubMenuElements) {
            highlightElement(element);
            String menuText = element.getText().trim();
            if (!menuText.isEmpty()) {
                gymSubMenus.add(menuText);
            }
        }
        return gymSubMenus;
    }
 
    /**
     * Highlights a WebElement with a red border and yellow background.
     * @param element The WebElement to highlight.
     */
    public void highlightElement(WebElement element) {
        if (driver instanceof JavascriptExecutor) {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].style.border='4px solid purple'; arguments[0].style.background='pink'", element);
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            js.executeScript("arguments[0].style.border=''; arguments[0].style.background=''", element);
        }
    }
}
 