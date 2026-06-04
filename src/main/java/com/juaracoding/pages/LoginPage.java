package com.juaracoding.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object untuk halaman Login (https://www.saucedemo.com/).
 */
public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ─── Locators ─────────────────────────────────────────────────────────────
    private final By usernameField   = By.id("user-name");
    private final By passwordField   = By.id("password");
    private final By loginButton     = By.id("login-button");
    private final By errorMessage    = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ─── Actions ──────────────────────────────────────────────────────────────

    /**
     * Mengisi field username.
     */
    public LoginPage enterUsername(String username) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField));
        field.clear();
        field.sendKeys(username);
        return this;
    }

    /**
     * Mengisi field password.
     */
    public LoginPage enterPassword(String password) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField));
        field.clear();
        field.sendKeys(password);
        return this;
    }

    /**
     * Klik tombol Login.
     */
    public LoginPage clickLogin() {
        wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
        return this;
    }

    /**
     * Shortcut: login dengan username dan password sekaligus.
     */
    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    // ─── Assertions / Getters ─────────────────────────────────────────────────

    /**
     * Mengembalikan pesan error yang tampil di halaman login.
     * Melempar TimeoutException jika elemen tidak muncul dalam batas waktu.
     */
    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).getText();
    }

    /**
     * Mengecek apakah elemen pesan error terlihat.
     */
    public boolean isErrorDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Mengecek apakah halaman login sedang ditampilkan
     * (URL mengandung saucedemo.com dan tidak ada halaman inventory).
     */
    public boolean isOnLoginPage() {
        return driver.getCurrentUrl().equals("https://www.saucedemo.com/");
    }
}
