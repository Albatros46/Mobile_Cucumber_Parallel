package com.servet.mobilebdd.pages;

import java.util.List;

import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;

public final class CartPage extends BasePage {

    @AndroidFindBy(id = AndroidIds.PREFIX + "itemsTV")
    private WebElement itemCount;

    @AndroidFindBy(id = AndroidIds.PREFIX + "titleTV")
    private List<WebElement> names;

    @AndroidFindBy(id = AndroidIds.PREFIX + "removeBt")
    private List<WebElement> removeButtons;

    @AndroidFindBy(uiAutomator = "new UiSelector().text(\"No Items\")")
    private WebElement noItems;

    public CartPage(AndroidDriver driver) {
        super(driver);
    }

    /** Waits until the cart screen is shown, so the next read sees this screen. */
    public CartPage waitUntilShown() {
        visible(itemCount);
        return this;
    }

    public String itemCountText() {
        return textOf(itemCount);
    }

    public List<String> productNames() {
        return textsOf(names, 1);
    }

    /** Waits until the cart has one product less, so the next read sees the change. */
    public void removeFirst() {
        // size is taken inside the wait; a stale list is retried, same as textsOf
        int before = wait.until(d -> {
            dismissNotResponding();
            try {
                int size = names.size();
                return size >= 1 ? size : null;
            } catch (StaleElementReferenceException e) {
                return null;
            }
        });
        tap(atLeast(removeButtons, 1).get(0));
        // reads names directly: productNames() waits for a product, which an emptied cart never has
        wait.until(d -> {
            dismissNotResponding();
            try {
                return names.size() < before;
            } catch (StaleElementReferenceException e) {
                return null;
            }
        });
    }

    public boolean isEmpty() {
        try {
            visible(noItems);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }
}
