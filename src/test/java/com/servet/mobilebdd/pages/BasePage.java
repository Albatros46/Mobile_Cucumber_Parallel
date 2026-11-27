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

    /** getText runs inside the wait, so a re-render cannot stale the element before the read. */
    protected String textOf(WebElement element) {
        return wait.until(d -> {
            dismissNotResponding();
            try {
                return element.isDisplayed() ? element.getText() : null;
            } catch (StaleElementReferenceException e) {
                return null; // retry even if the wait does not ignore this exception
            }
        });
    }

    /** Size and texts are read in one wait, so a re-render cannot stale the list between them. */
    protected List<String> textsOf(List<WebElement> elements, int atLeast) {
        return wait.until(d -> {
            dismissNotResponding();
            try {
                List<String> texts = elements.stream().map(WebElement::getText).toList();
                // the list can shrink while it is read, so the count is checked on what was collected
                return texts.size() >= atLeast ? texts : null;
            } catch (StaleElementReferenceException e) {
                return null; // retry even if the wait does not ignore this exception
            }
        });
    }

    /** Waits until the list holds at least count elements, then returns it. */
    protected List<WebElement> atLeast(List<WebElement> elements, int count) {
        wait.until(d -> {
            dismissNotResponding();
            return elements.size() >= count;
        });
        return elements;
    }

    /** Lookup, clear and typing share one wait, so a re-render before sendKeys is retried. */
    protected void type(WebElement field, String text) {
        wait.until(d -> {
            dismissNotResponding();
            try {
                if (!field.isDisplayed()) {
                    return null;
                }
                field.clear();
                if (!text.isEmpty()) { // empty input means "leave the field blank"
                    field.sendKeys(text);
                }
                return true;
            } catch (StaleElementReferenceException e) {
                return null; // retry even if the wait does not ignore this exception
            }
        });
    }

    // Android shows an "isn't responding" dialog over any app on a loaded emulator; its Wait button clears it
    protected void dismissNotResponding() {
        List<WebElement> dialogs = driver.findElements(AppiumBy.id("android:id/aerr_wait"));
        if (!dialogs.isEmpty()) {
            dialogs.get(0).click();
        }
    }
}
