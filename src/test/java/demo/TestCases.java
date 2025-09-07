package demo;

import java.io.File;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import demo.wrappers.Wrappers;

public class TestCases {
    ChromeDriver driver;
    Wrappers w;

    @Test(priority=1)
    public void testCase01() throws Exception {
        System.out.println("----Test Case 1: Collect Hockey Score Data started ----");
        driver.get("https://www.scrapethissite.com/pages/");
        w.click(By.linkText("Hockey Teams: Forms, Searching and Pagination"));
        System.out.println("The 'Hockey Teams: Forms, Searching and Pagination' page opens up.");
        Thread.sleep(2000);
        System.out.println("Starting hockey team data extraction...");
        ArrayList<HashMap<String, Object>> teamData = new ArrayList<>();
        for (int page = 1; page <= 4; page++) {
            List<WebElement> rows = w.findElements(By.cssSelector(".table tbody tr"));
            Thread.sleep(2000);
            for (int i = 1; i < rows.size(); i++) {
                WebElement row = rows.get(i);
                String teamName = row.findElement(By.xpath(".//td[@class='name']")).getText();
                String yearStr = row.findElement(By.xpath(".//td[@class='year']")).getText();
                String winPctStr = row.findElement(By.xpath(".//td[@class='wins']")).getText();
                System.out.println("The Team name is: "+teamName+", The year is: "+yearStr+", The wins are: "+winPctStr);
                double winPct = Double.parseDouble(winPctStr);

                if (winPct < 0.40) {
                    HashMap<String, Object> record = new HashMap<>();
                    record.put("epochTime", System.currentTimeMillis());
                    record.put("teamName", teamName);
                    record.put("year", Integer.parseInt(yearStr));
                    record.put("winPct", winPct);
                    teamData.add(record);
                }
            }

            if (page < 4) {
                WebElement nextBtn = w.findElements(By.xpath("//a[@aria-label='Next']")).get(0);
                w.scrollIntoView(nextBtn);
                nextBtn.click();
            }
        }
        System.out.println("Finished extracting hockey team data.");
        w.writeJson(teamData, "output/hockey-team-data.json");
        System.out.println("Hockey team data saved to output/hockey-team-data.json!");
        System.out.println("---- Test Case 1 completed ----");
    }

    @Test(priority=2)
    public void testCase02() throws Exception {
        
        driver.get("https://www.scrapethissite.com/pages/");
        System.out.println("---- Test Case 2: Collect Film Award Data started ----");
        w.click(By.linkText("Oscar Winning Films: AJAX and Javascript"));
        System.out.println("The 'Oscar Winning Films: AJAX and Javascript' page is opened up.");
        System.out.println("Starting Oscar winner data extraction...");
        ArrayList<HashMap<String, Object>> movieList = new ArrayList<>();

        List<WebElement> yearElements = w.findElements(By.cssSelector("div.col-md-12.text-center > a.year-link"));

        for (int y = 0; y < yearElements.size(); y++) {
            WebElement yearElement = yearElements.get(y);
            String year = w.getText(yearElement);
            yearElement.click();
            List<WebElement> movies = w.findElements(By.cssSelector(".table tbody tr"));
            int count = Math.min(5, movies.size());

            for (int i = 1; i < count; i++) {
                WebElement movie = movies.get(i);
                String title = w.getText(movie.findElement(By.cssSelector("td.film-title")));
                String nomination = w.isElementPresent(By.cssSelector("td.film-nominations")) 
                        ? w.getText(movie.findElement(By.cssSelector("td.film-nominations"))) 
                        : "";
                String awards = w.isElementPresent(By.cssSelector("td.film-awards")) 
                        ? w.getText(movie.findElement(By.cssSelector("td.film-awards"))) 
                        : "";

                boolean isWinner = movie.getAttribute("class").contains("film-best-picture");
                System.out.println("The movie name is: "+title+", nominations: "+nomination+", awards: "+awards+", is a best picture: "+isWinner);
                HashMap<String, Object> record = new HashMap<>();
                record.put("epochTime", Instant.now().getEpochSecond());
                record.put("year", year);
                record.put("title", title);
                record.put("nomination", nomination);
                record.put("awards", awards);
                record.put("isWinner", isWinner);

                movieList.add(record);
            }

            w.navigateBack(); 
        }
        System.out.println("Finished extracting Oscar winner data.");    
        String outputFile = "output/oscar-winner-data.json";
        w.writeJson(movieList, outputFile);

        File file = new File(outputFile);
        Assert.assertTrue(file.exists(), "JSON file does not exist");
        Assert.assertTrue(file.length() > 0, "JSON file is empty");

        System.out.println("Oscar winner data saved to " + outputFile);
        System.out.println("---- Test Case 2: Completed ----");
    }

    @BeforeTest
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();
        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log"); 
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();

        w = new Wrappers(driver);
    }

    @AfterTest
    public void endTest() {
        if (driver != null) {
            driver.close();
            driver.quit();
        }
    }

    
}
