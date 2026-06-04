package com.juaracoding.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object untuk seluruh alur halaman Checkout:
 *   1. Checkout: Your Information  (checkout-step-one.html)
 *   2. Checkout: Overview          (checkout-step-two.html)
 *   3. Checkout: Complete          (checkout-complete.html)
 */
public class CheckoutPage {

    private final WebDriver     driver;
    private final WebDriverWait wait;

    // ─── Step 1 – Your Information ────────────────────────────────────────────
    private final By firstNameField  = By.id("first-name");
    private final By lastNameField   = By.id("last-name");
    private final By postalCodeField = By.id("postal-code");
    private final By continueButton  = By.id("continue");
    private final By cancelButton    = By.id("cancel");
    private final By stepOneError    = By.cssSelector("[data-test='error']");

    // ─── Step 2 – Overview ────────────────────────────────────────────────────
    private final By overviewHeader  = By.cssSelector(".title");
    private final By finishButton    = By.id("finish");
    private final By summaryTotal    = By.cssSelector(".summary_total_label");

    // ─── Step 3 – Complete ────────────────────────────────────────────────────
    private final By completeHeader  = By.cssSelector(".complete-header");
    private final By completeText    = By.cssSelector(".complete-text");
    private final By backHomeButton  = By.id("back-to-products");

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ─── Step 1 Actions ───────────────────────────────────────────────────────

    /**
     * Mengisi form informasi pengiriman.
     */
    public CheckoutPage fillShippingInfo(String firstName, String lastName, String postalCode) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameField))
                .sendKeys(firstName);
        driver.findElement(lastNameField).sendKeys(lastName);
        driver.findElement(postalCodeField).sendKeys(postalCode);
        return this;
    }

    /**
     * Klik tombol Continue setelah mengisi informasi pengiriman.
     */
    public CheckoutPage clickContinue() {
        wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();
        return this;
    }

    /**
     * Klik tombol Cancel untuk membatalkan checkout.
     */
    public void clickCancel() {
        wait.until(ExpectedConditions.elementToBeClickable(cancelButton)).click();
    }

    /**
     * Mendapatkan pesan error di halaman Step 1.
     */
    public String getStepOneErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(stepOneError)).getText();
    }

    // ─── Step 2 Actions ───────────────────────────────────────────────────────

    /**
     * Klik tombol Finish di halaman Overview.
     */
    public CheckoutPage clickFinish() {
        wait.until(ExpectedConditions.elementToBeClickable(finishButton)).click();
        return this;
    }

    /**
     * Mendapatkan teks total harga di halaman Overview.
     * Contoh: "Total: $43.18"
     */
    public String getSummaryTotal() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(summaryTotal)).getText();
    }

    /**
     * Mendapatkan teks header di halaman Overview ("Checkout: Overview").
     */
    public String getOverviewHeaderText() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(overviewHeader)).getText();
    }

    // ─── Step 3 Getters ───────────────────────────────────────────────────────

    /**
     * Mendapatkan teks header sukses ("Thank you for your order!").
     */
    public String getCompleteHeaderText() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(completeHeader)).getText();
    }

    /**
     * Mendapatkan teks deskripsi sukses.
     */
    public String getCompleteText() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(completeText)).getText();
    }

    /**
     * Klik tombol Back Home di halaman Complete.
     */
    public void clickBackHome() {
        wait.until(ExpectedConditions.elementToBeClickable(backHomeButton)).click();
    }

    // ─── Page Validators ──────────────────────────────────────────────────────

    public boolean isOnStepOnePage() {
        return driver.getCurrentUrl().contains("checkout-step-one");
    }

    public boolean isOnStepTwoPage() {
        return driver.getCurrentUrl().contains("checkout-step-two");
    }

    public boolean isOnCompletePage() {
        return driver.getCurrentUrl().contains("checkout-complete");
    }
}
