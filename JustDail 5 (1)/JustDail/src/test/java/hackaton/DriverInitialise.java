//DriverInitialise:
package hackaton;
 
import java.time.Duration;
 
import org.openqa.selenium.WebDriver;

import org.openqa.selenium.chrome.ChromeDriver;

import org.openqa.selenium.edge.EdgeDriver;
 
public class DriverInitialise {

	public static WebDriver driver;

    public static void launchBrowser(String browserType) {

        if (browserType.equalsIgnoreCase("chrome")) {

        	System.setProperty("webdriver.chrome.driver", "C:\\Users\\2425553\\Downloads\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");
            driver = new ChromeDriver();

        } else if (browserType.equalsIgnoreCase("edge")) {

        	System.setProperty("webdriver.edge.driver", "C:\\Users\\2425553\\Downloads\\edgedriver_win64\\msedgedriver.exe");
        	 
            driver = new EdgeDriver();

        } else {

            System.out.println("Unsupported browser: " + browserType);

            return;

        }

        driver.manage().window().maximize();

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(3));

    }

    public static void closeBrowser() {

        if (driver != null) {

            driver.quit(); // better than close() to end the session completely

        }

    }
 
 
}

 