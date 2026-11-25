package com.servet.mobilebdd.pages;

import java.util.List;

import org.openqa.selenium.WebElement;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;

/**
 * Only the first card may be tapped: opening any other card crashes the app (known defect MDA-03),
 * so this page offers no way to open another one.
 */
public final class CatalogPage extends BasePage {

    @AndroidFindBy(uiAutomator = "new UiSelector().text(\"Products\")")
    private WebElement screen;

    @AndroidFindBy(id = AndroidIds.PREFIX + "titleTV")
    private List<WebElement> names;

    @AndroidFindBy(id = AndroidIds.PREFIX + "priceTV")
    private List<WebElement> prices;

    // the app opens a product from its picture
    @AndroidFindBy(id = AndroidIds.PREFIX + "productIV")
    private List<WebElement> pictures;

    public CatalogPage(AndroidDriver driver) {
        super(driver);
    }

    public CatalogPage waitUntilShown() {
        visible(screen);
        return this;
    }

    public String firstProductName() {
        return textOf(atLeast(names, 1).get(0));
    }

    public String firstProductPrice() {
        return textOf(atLeast(prices, 1).get(0));
    }

    public ProductPage openFirstProduct() {
        tap(atLeast(pictures, 1).get(0));
        return new ProductPage(driver).waitUntilShown();
    }
}
