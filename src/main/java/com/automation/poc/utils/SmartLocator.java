package com.automation.poc.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class SmartLocator {

    private static final Logger logger = LoggerFactory.getLogger(SmartLocator.class);

    /**
     * Sequential strategy:
     * Attempts to locate an element using primary and fallback locators.
     * Each locator is tried in sequence with its own timeout.
     */
    public static WebElement waitForElementSequential(WebDriver driver,
                                                      String elementName,
                                                      int timeoutSeconds,
                                                      By... locators) {
        for (int i = 0; i < locators.length; i++) {
            By locator = locators[i];
            try {
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
                WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));

                if (i == 0) {
                    logger.info("✅ Element '{}' identified using PRIMARY locator: {}", elementName, locator);
                } else {
                    logger.warn("⚠️ Element '{}' identified using FALLBACK{} locator: {}", elementName, i, locator);
                }
                return element;
            } catch (TimeoutException e) {
                logger.debug("Locator {} for '{}' did not resolve within {}s", locator, elementName, timeoutSeconds);
            } catch (Exception e) {
                logger.error("Unexpected error while locating '{}': {}", elementName, e.getMessage());
            }
        }

        logger.error("❌ All locators failed to identify element '{}' within {}s", elementName, timeoutSeconds);
        return null;
    }

    /**
     * OR-based strategy:
     * Attempts to locate an element using multiple locators in parallel (OR condition).
     * All locators are tried within a single timeout window.
     */
    public static WebElement waitForElementOr(WebDriver driver,
                                              String elementName,
                                              int timeoutSeconds,
                                              By... locators) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));

            // Build array of ExpectedCondition<?> for OR
            ExpectedCondition<?>[] conditions = new ExpectedCondition<?>[locators.length];
            for (int i = 0; i < locators.length; i++) {
                conditions[i] = ExpectedConditions.presenceOfElementLocated(locators[i]);
            }

            // Wait until at least one locator resolves
            wait.until(ExpectedConditions.or(conditions));

            // After OR succeeds, check each locator individually
            for (int i = 0; i < locators.length; i++) {
                By locator = locators[i];
                try {
                    WebElement element = driver.findElement(locator);
                    if (element != null) {
                        if (i == 0) {
                            logger.info("✅ Element '{}' identified using PRIMARY locator: {}", elementName, locator);
                        } else {
                            logger.warn("⚠️ Element '{}' identified using FALLBACK{} locator: {}", elementName, i, locator);
                        }
                        return element;
                    }
                } catch (Exception e) {
                    if (i == 0) {
                        logger.warn("❌ PRIMARY locator failed for '{}': {}", elementName, locator);
                    } else {
                        logger.debug("Fallback{} locator failed for '{}': {}", i, elementName, locator);
                    }
                }
            }

            logger.error("❌ SLA breach: element '{}' not available within {}s", elementName, timeoutSeconds);
            return null;
        } catch (TimeoutException e) {
            logger.error("❌ SLA breach: element '{}' not available within {}s", elementName, timeoutSeconds);
            return null;
        } catch (Exception e) {
            logger.error("Unexpected error while locating '{}': {}", elementName, e.getMessage());
            return null;
        }
    }

}
