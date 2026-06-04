package com.juaracoding.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object untuk halaman Inventory / Products.
 * URL: https://www.saucedemo.com/inventory.html
 */
public class InventoryPage {

    private final WebDriver    driver;
    private final WebDriverWait wait;

    // ─── Locators ─────────────────────────────────────────────────────────────
    private final By pageHeader        = By.cssSelector(".title");
    private final By sortDropdown      = By.cssSelector("[data-test='product-sort-container']");
    private final By productNames      = By.cssSelector(".inventory_item_name");
    private final By productPrices     = By.cssSelector(".inventory_item_price");
    private final By addToCartButtons  = By.cssSelector("[data-test^='add-to-cart']");
    private final By cartBadge         = By.cssSelector(".shopping_cart_badge");

    public InventoryPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    /**
     * Memilih opsi sort dari dropdown.
     *
     * @param value nilai option — "az", "za", "lohi", "hilo"
     */
    public InventoryPage sortBy(String value) {
        WebElement dropdown = wait.until(
                ExpectedConditions.visibilityOfElementLocated(sortDropdown));
        new Select(dropdown).selectByValue(value);
        return this;
    }

    /**
     * Menambahkan produk ke keranjang berdasarkan indeks (0-based).
     * Contoh: addToCart(0) → produk pertama.
     */
    public InventoryPage addToCartByIndex(int index) {
        List<WebElement> buttons = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(addToCartButtons));
        if (index < buttons.size()) {
            buttons.get(index).click();
        }
        return this;
    }

    /**
     * Klik icon keranjang untuk menuju halaman Cart.
     */
    public void goToCart() {
        driver.findElement(By.cssSelector(".shopping_cart_link")).click();
    }

    // ─── Getters / Assertions ─────────────────────────────────────────────────

    /**
     * Mengambil teks header halaman ("Products").
     */
    public String getPageHeaderText() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(pageHeader)).getText();
    }

    /**
     * Mengambil nama produk pertama yang tampil di halaman.
     */
    public String getFirstProductName() {
        List<WebElement> names = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(productNames));
        return names.isEmpty() ? "" : names.get(0).getText();
    }

    /**
     * Mengambil nama produk terakhir yang tampil di halaman.
     */
    public String getLastProductName() {
        List<WebElement> names = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(productNames));
        return names.isEmpty() ? "" : names.get(names.size() - 1).getText();
    }

    /**
     * Mengambil harga produk pertama (sebagai double).
     * Contoh teks: "$7.99" → 7.99
     */
    public double getFirstProductPrice() {
        List<WebElement> prices = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(productPrices));
        if (prices.isEmpty()) return -1;
        String raw = prices.get(0).getText().replace("$", "").trim();
        return Double.parseDouble(raw);
    }

    /**
     * Mengambil harga produk kedua (sebagai double).
     */
    public double getSecondProductPrice() {
        List<WebElement> prices = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(productPrices));
        if (prices.size() < 2) return -1;
        String raw = prices.get(1).getText().replace("$", "").trim();
        return Double.parseDouble(raw);
    }

    /**
     * Mengambil angka badge keranjang.
     * Mengembalikan 0 jika badge tidak ada.
     */
    public int getCartBadgeCount() {
        try {
            return Integer.parseInt(driver.findElement(cartBadge).getText());
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Memastikan kita berada di halaman Inventory.
     */
    public boolean isOnInventoryPage() {
        return driver.getCurrentUrl().contains("/inventory.html");
    }
}
