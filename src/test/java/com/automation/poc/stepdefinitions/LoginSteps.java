package com.automation.poc.stepdefinitions;

import com.automation.poc.utils.DriverManager;
import com.automation.poc.utils.SmartLocator;
import com.automation.poc.utils.Verifier;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginSteps {
    private static final Logger logger = LoggerFactory.getLogger(LoginSteps.class);
    private final WebDriver driver = DriverManager.getDriver();

    @Given("I open the SauceDemo login page")
    public void i_open_the_saucedemo_login_page() {
        driver.get("https://www.saucedemo.com/");
        logger.info("Opened SauceDemo login page");
    }

    @Then("the username field should be displayed, enabled, and visible")
    public void verify_username_field() {
        logger.debug("Verifying username field...");
        WebElement username = SmartLocator.waitForElementOr(
                driver,
                "Username Field",
                5,
                By.id("user-name"),
                By.cssSelector("[data-test='username']"),
                By.xpath("//input[@name='user-name']")
        );
        Verifier.verify("Username Field", username != null && username.isDisplayed() && username.isEnabled());
    }

    @Then("the password field should be displayed, enabled, and visible")
    public void verify_password_field() {
        logger.debug("Verifying password field...");
        WebElement password = SmartLocator.waitForElementOr(
                driver,
                "Password Field",
                5,
                By.id("password"),
                By.cssSelector("[data-test='password']"),
                By.xpath("//input[@name='password']")
        );
        Verifier.verify("Password Field", password != null && password.isDisplayed() && password.isEnabled());
    }

    @Then("the login button should be displayed and enabled")
    public void verify_login_button() {
        logger.debug("Verifying login button...");
        WebElement loginBtn = SmartLocator.waitForElementOr(
                driver,
                "Login Button",
                5,
                By.id("login-button"),
                By.cssSelector("[data-test='login-button']"),
                By.xpath("//input[@value='Login']")
        );
        Verifier.verify("Login Button", loginBtn != null && loginBtn.isDisplayed() && loginBtn.isEnabled());
        // No driver.quit() here — Hooks will handle cleanup
    }
}
