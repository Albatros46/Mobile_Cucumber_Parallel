package com.servet.mobilebdd.pages;

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;

public final class LoginPage extends BasePage {

    @AndroidFindBy(id = AndroidIds.PREFIX + "menuIV")
    private WebElement menuButton;

    @AndroidFindBy(uiAutomator = "new UiSelector().text(\"Log In\")")
    private WebElement logInMenuItem;

    @AndroidFindBy(id = AndroidIds.PREFIX + "nameET")
    private WebElement username;

    @AndroidFindBy(id = AndroidIds.PREFIX + "passwordET")
    private WebElement password;

    @AndroidFindBy(id = AndroidIds.PREFIX + "loginBtn")
    private WebElement loginButton;

    public LoginPage(AndroidDriver driver) {
        super(driver);
    }

    public LoginPage openFromMenu() {
        tap(menuButton);
        tap(logInMenuItem);
        visible(loginButton);
        return this;
    }

    public void logIn(String user, String pass) {
        type(username, user);
        type(password, pass);
        tap(loginButton);
    }

    /** True when the message is on screen; matched by text, so it does not depend on which field shows it. */
    public boolean showsMessage(String message) {
        requireNoQuote(message);
        try {
            visible(AppiumBy.androidUIAutomator("new UiSelector().text(\"" + message + "\")"));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** A logged-in user sees "Log Out" in the menu instead of "Log In". */
    public boolean isLoggedIn() {
        try {
            tap(menuButton);
            visible(AppiumBy.androidUIAutomator("new UiSelector().text(\"Log Out\")"));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private void type(WebElement field, String text) {
        WebElement element = visible(field);
        element.clear();
        if (!text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    // the text goes into a locator string, so quotes would break it
    private static void requireNoQuote(String text) {
        if (text.contains("\"")) {
            throw new IllegalArgumentException("Message must not contain quotes: " + text);
        }
    }
}
