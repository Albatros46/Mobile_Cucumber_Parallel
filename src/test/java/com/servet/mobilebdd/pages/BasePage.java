package com.servet.mobilebdd.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.support.PageFactory;

public abstract class BasePage {

    protected final AndroidDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Integer.getInteger("wait.seconds", 30)));
        this.wait.ignoring(StaleElementReferenceException.class);
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ZERO), this);
    }

    protected WebElement visible(WebElement element) {
        return wait.until(d -> {
            dismissNotResponding();
            return element.isDisplayed() ? element : null;
        });
    }

    protected WebElement visible(By locator) {
        return wait.until(d -> {
            dismissNotResponding();
            return d.findElements(locator).stream().filter(WebElement::isDisplayed).findFirst().orElse(null);
        });
    }

    protected void tap(WebElement element) {
        visible(element).click();
    }

    protected String textOf(WebElement element) {
        return visible(element).getText();
    }

    /** Waits until the list holds at least count elements, then returns it. */
    protected List<WebElement> atLeast(List<WebElement> elements, int count) {
        wait.until(d -> {
            dismissNotResponding();
            return elements.size() >= count;
        });
        return elements;
    }

    // Android shows an "isn't responding" dialog over any app on a loaded emulator; its Wait button clears it
    private void dismissNotResponding() {
        List<WebElement> dialogs = driver.findElements(AppiumBy.id("android:id/aerr_wait"));
        if (!dialogs.isEmpty()) {
            dialogs.get(0).click();
        }
    }
}
