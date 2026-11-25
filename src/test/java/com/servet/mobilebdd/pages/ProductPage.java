package com.servet.mobilebdd.pages;

import java.util.List;

import org.openqa.selenium.WebElement;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;

public final class ProductPage extends BasePage {

    @AndroidFindBy(id = AndroidIds.PREFIX + "productTV")
    private WebElement name;

    @AndroidFindBy(id = AndroidIds.PREFIX + "noTV")
    private WebElement quantityLabel;

    @AndroidFindBy(id = AndroidIds.PREFIX + "plusIV")
    private WebElement plusButton;

    @AndroidFindBy(id = AndroidIds.PREFIX + "minusIV")
    private WebElement minusButton;

    @AndroidFindBy(id = AndroidIds.PREFIX + "cartBt")
    private WebElement addToCartButton;

    @AndroidFindBy(id = AndroidIds.PREFIX + "cartIV")
    private WebElement cartIcon;

    public ProductPage(AndroidDriver driver) {
        super(driver);
    }

    /** Waits until the detail screen is shown, so taps hit this screen and not the previous one. */
    public ProductPage waitUntilShown() {
        visible(name);
        visible(addToCartButton);
        return this;
    }

    public String name() {
        return textOf(name);
    }

    public int quantity() {
        return Integer.parseInt(textOf(quantityLabel).trim());
    }

    /** Waits until the quantity has changed, so the next read sees the new value. */
    public void increase() {
        changeQuantity(plusButton);
    }

    public void decrease() {
        changeQuantity(minusButton);
    }

    /** Waits until the cart badge shows the expected count, so the add is confirmed. */
    public void addToCart() {
        int expected = cartCount() + quantity();
        tap(addToCartButton);
        wait.until(d -> cartCount() == expected);
    }

    public CartPage openCart() {
        tap(cartIcon);
        return new CartPage(driver).waitUntilShown();
    }

    private void changeQuantity(WebElement button) {
        int before = quantity();
        tap(button);
        wait.until(d -> quantity() != before);
    }

    /** Cart badge count; 0 when the badge is absent, which findElements reports without throwing. */
    private int cartCount() {
        List<WebElement> badges = driver.findElements(AppiumBy.id(AndroidIds.PREFIX + "cartTV"));
        if (badges.isEmpty() || badges.get(0).getText().isBlank()) {
            return 0;
        }
        return Integer.parseInt(badges.get(0).getText().trim());
    }
}
