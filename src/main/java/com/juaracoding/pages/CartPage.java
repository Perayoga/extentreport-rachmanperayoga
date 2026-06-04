package com.juaracoding.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object untuk halaman Cart / Keranjang Belanja.
 * URL: https://www.saucedemo.com/cart.html
 */
public class CartPage {

    private final WebDriver     driver;
    private final WebDriverWait wait;

    // ─── Locators ─────────────────────────────────────────────────────────────
    private final By pageHeader      = By.cssSelector(".title");
    private final By cartItems       = By.cssSelector(".cart_item");
    private final By checkoutButton  = By.id("checkout");
    private final By continueShoppingButton = By.id("continue-shopping");

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    /**
     * Klik tombol Checkout untuk menuju halaman pengisian informasi pengiriman.
     */
    public void clickCheckout() {
        wait.until(ExpectedConditions.elementToBeClickable(checkoutButton)).click();
    }

    /**
     * Klik tombol Continue Shopping untuk kembali ke halaman Inventory.
     */
    public void clickContinueShopping() {
        wait.until(ExpectedConditions.elementToBeClickable(continueShoppingButton)).click();
    }

    // ─── Getters / Assertions ─────────────────────────────────────────────────

    /**
     * Mengambil teks header halaman keranjang ("Your Cart").
     */
    public String getPageHeaderText() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(pageHeader)).getText();
    }

    /**
     * Menghitung jumlah item yang ada di keranjang.
     */
    public int getCartItemCount() {
        List<WebElement> items = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(cartItems));
        return items.size();
    }

    /**
     * Memastikan kita berada di halaman Cart.
     */
    public boolean isOnCartPage() {
        return driver.getCurrentUrl().contains("/cart.html");
    }
}
