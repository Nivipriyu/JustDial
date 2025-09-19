package hackaton;



import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
 
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
 
public class ScreenShot {   
        public static void takeScreenshot(WebDriver driver, String browser, String stepName) {
            try {
                File folder = new File("screenshots");
                if (!folder.exists()) {
                     folder.mkdirs();
                    System.out.println("Created folder: " + folder.getAbsolutePath());
                }
     
                File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                File dest = new File(folder, stepName + "_" + browser + ".png");
     
                // ✅ Overwrite existing screenshot
                Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
     
                System.out.println("Screenshot saved: " + dest.getAbsolutePath());
            } catch (IOException e) {
                System.out.println("Failed to save screenshot for " + stepName);
                e.printStackTrace();
            }
        }
}
 