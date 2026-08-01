package com.automation.poc.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DriverManager {
    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    private static final ThreadLocal<String> browserName = new ThreadLocal<>();
    private static final Logger logger = LoggerFactory.getLogger(DriverManager.class);

    public static void setBrowser(String browser) {
        browserName.set(browser);
    }

    public static WebDriver getDriver() {
        if (driver.get() == null) {
            String browser = browserName.get() != null ? browserName.get() : "chrome";
            boolean isHeadless = Boolean.parseBoolean(System.getProperty("headless", "true")); // Default to true for CI
            WebDriver webDriver;

            switch (browser.toLowerCase()) {
                case "firefox":
                    FirefoxOptions firefoxOptions = new FirefoxOptions();
                    if (isHeadless) firefoxOptions.addArguments("-headless");
                    webDriver = new FirefoxDriver(firefoxOptions);
                    logger.info("Launching Firefox browser (Headless: {})...", isHeadless);
                    break;

                case "chrome":
                default:
                    ChromeOptions chromeOptions = new ChromeOptions();
                    if (isHeadless) {
                        chromeOptions.addArguments("--headless=new");
                        chromeOptions.addArguments("--disable-gpu");
                        chromeOptions.addArguments("--window-size=1920,1080");
                    }
                    webDriver = new ChromeDriver(chromeOptions);
                    logger.info("Launching Chrome browser (Headless: {})...", isHeadless);
                    break;
            }
            webDriver.manage().window().maximize();
            driver.set(webDriver);
        }
        return driver.get();
    }

    public static void quitDriver() {
        if (driver.get() != null) {
            logger.info("Closing browser...");
            driver.get().quit();
            driver.remove();
            browserName.remove();
        }
    }
}