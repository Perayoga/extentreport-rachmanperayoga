package com.juaracoding.tests;

import com.aventstack.extentreports.Status;
import com.juaracoding.base.BaseTest;
import com.juaracoding.pages.InventoryPage;
import com.juaracoding.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * LoginTest – Skenario pengujian Fitur 1: Login (Autentikasi)
 *
 * ✅ Positif : Login dengan kredensial valid → masuk ke halaman Products
 * ❌ Negatif : Login password salah          → muncul pesan error
 * ❌ Negatif : Login username kosong          → muncul pesan error
 * ❌ Negatif : Login password kosong          → muncul pesan error
 */
public class LoginTest extends BaseTest {

    // ─── Konstanta Kredensial ─────────────────────────────────────────────────
    private static final String VALID_USERNAME   = "standard_user";
    private static final String VALID_PASSWORD   = "secret_sauce";
    private static final String INVALID_PASSWORD = "wrong_password";
    private static final String LOCKED_USERNAME  = "locked_out_user";

    // ═════════════════════════════════════════════════════════════════════════
    // POSITIF
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * TC-LOGIN-01 | Positif: Login dengan kredensial valid.
     * Verifikasi: Header "Products" muncul dan URL berisi /inventory.html
     */
    @Test(groups = {"login", "smoke"}, priority = 1,
            description = "Login sukses dengan username dan password yang valid")
    public void testLoginValidCredentials() {
        getExtentTest().assignCategory("Login").assignAuthor("Rachman Perayoga");
        getExtentTest().log(Status.INFO, "TC-LOGIN-01: Memulai test login dengan kredensial valid");

        LoginPage loginPage = new LoginPage(getDriver());

        getExtentTest().log(Status.INFO,
                "Mengisi username: " + VALID_USERNAME + " dan password: " + VALID_PASSWORD);
        loginPage.login(VALID_USERNAME, VALID_PASSWORD);

        InventoryPage inventoryPage = new InventoryPage(getDriver());
        String headerText = inventoryPage.getPageHeaderText();

        getExtentTest().log(Status.INFO, "Header yang tampil: '" + headerText + "'");

        Assert.assertEquals(headerText, "Products",
                "[FAIL] Header halaman bukan 'Products'. Actual: " + headerText);
        Assert.assertTrue(inventoryPage.isOnInventoryPage(),
                "[FAIL] URL tidak mengarah ke /inventory.html. URL: " + getDriver().getCurrentUrl());

        getExtentTest().log(Status.PASS,
                "Login berhasil! Pengguna diarahkan ke halaman Products.");
    }

    // ═════════════════════════════════════════════════════════════════════════
    // NEGATIF
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * TC-LOGIN-02 | Negatif: Login dengan password yang salah.
     * Verifikasi: Pesan error muncul dan pengguna tetap di halaman login.
     */
    @Test(groups = {"login", "regression"}, priority = 2,
            description = "Login gagal dengan password yang salah")
    public void testLoginInvalidPassword() {
        getExtentTest().assignCategory("Login").assignAuthor("Rachman Perayoga");
        getExtentTest().log(Status.INFO, "TC-LOGIN-02: Memulai test login dengan password salah");

        LoginPage loginPage = new LoginPage(getDriver());

        getExtentTest().log(Status.INFO,
                "Mengisi username: " + VALID_USERNAME + " dan password: " + INVALID_PASSWORD);
        loginPage.login(VALID_USERNAME, INVALID_PASSWORD);

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "[FAIL] Pesan error tidak muncul padahal password salah.");

        String errorMsg = loginPage.getErrorMessage();
        getExtentTest().log(Status.INFO, "Pesan error yang tampil: '" + errorMsg + "'");

        Assert.assertTrue(errorMsg.contains("Username and password do not match"),
                "[FAIL] Pesan error tidak sesuai. Actual: " + errorMsg);
        Assert.assertTrue(loginPage.isOnLoginPage(),
                "[FAIL] Pengguna tidak seharusnya berpindah halaman saat login gagal.");

        getExtentTest().log(Status.PASS,
                "Login ditolak dengan benar. Pesan error tampil: " + errorMsg);
    }

    /**
     * TC-LOGIN-03 | Negatif: Login dengan username kosong.
     * Verifikasi: Pesan error muncul yang meminta username diisi.
     */
    @Test(groups = {"login", "regression"}, priority = 3,
            description = "Login gagal ketika username dikosongkan")
    public void testLoginEmptyUsername() {
        getExtentTest().assignCategory("Login").assignAuthor("Rachman Perayoga");
        getExtentTest().log(Status.INFO, "TC-LOGIN-03: Memulai test login dengan username kosong");

        LoginPage loginPage = new LoginPage(getDriver());

        getExtentTest().log(Status.INFO, "Mengosongkan username, mengisi password: " + VALID_PASSWORD);
        loginPage.login("", VALID_PASSWORD);

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "[FAIL] Pesan error tidak muncul padahal username dikosongkan.");

        String errorMsg = loginPage.getErrorMessage();
        getExtentTest().log(Status.INFO, "Pesan error yang tampil: '" + errorMsg + "'");

        Assert.assertTrue(errorMsg.contains("Username is required"),
                "[FAIL] Pesan error tidak sesuai. Actual: " + errorMsg);

        getExtentTest().log(Status.PASS,
                "Login ditolak dengan benar saat username kosong. Pesan: " + errorMsg);
    }

    /**
     * TC-LOGIN-04 | Negatif: Login dengan password kosong.
     * Verifikasi: Pesan error muncul yang meminta password diisi.
     */
    @Test(groups = {"login", "regression"}, priority = 4,
            description = "Login gagal ketika password dikosongkan")
    public void testLoginEmptyPassword() {
        getExtentTest().assignCategory("Login").assignAuthor("Rachman Perayoga");
        getExtentTest().log(Status.INFO, "TC-LOGIN-04: Memulai test login dengan password kosong");

        LoginPage loginPage = new LoginPage(getDriver());

        getExtentTest().log(Status.INFO, "Mengisi username: " + VALID_USERNAME + ", mengosongkan password");
        loginPage.login(VALID_USERNAME, "");

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "[FAIL] Pesan error tidak muncul padahal password dikosongkan.");

        String errorMsg = loginPage.getErrorMessage();
        getExtentTest().log(Status.INFO, "Pesan error yang tampil: '" + errorMsg + "'");

        Assert.assertTrue(errorMsg.contains("Password is required"),
                "[FAIL] Pesan error tidak sesuai. Actual: " + errorMsg);

        getExtentTest().log(Status.PASS,
                "Login ditolak dengan benar saat password kosong. Pesan: " + errorMsg);
    }

    /**
     * TC-LOGIN-05 | Negatif: Login dengan akun yang dikunci (locked_out_user).
     * Verifikasi: Pesan error khusus locked out ditampilkan.
     */
    @Test(groups = {"login", "regression"}, priority = 5,
            description = "Login gagal dengan akun yang dikunci")
    public void testLoginLockedOutUser() {
        getExtentTest().assignCategory("Login").assignAuthor("Rachman Perayoga");
        getExtentTest().log(Status.INFO, "TC-LOGIN-05: Memulai test login dengan akun terkunci");

        LoginPage loginPage = new LoginPage(getDriver());

        getExtentTest().log(Status.INFO,
                "Mengisi username: " + LOCKED_USERNAME + " dan password: " + VALID_PASSWORD);
        loginPage.login(LOCKED_USERNAME, VALID_PASSWORD);

        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "[FAIL] Pesan error tidak muncul padahal akun terkunci.");

        String errorMsg = loginPage.getErrorMessage();
        getExtentTest().log(Status.INFO, "Pesan error yang tampil: '" + errorMsg + "'");

        Assert.assertTrue(errorMsg.contains("Sorry, this user has been locked out"),
                "[FAIL] Pesan error tidak sesuai. Actual: " + errorMsg);

        getExtentTest().log(Status.PASS,
                "Login ditolak dengan benar untuk akun terkunci. Pesan: " + errorMsg);
    }
}
