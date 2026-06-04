package com.juaracoding.tests;

import com.aventstack.extentreports.Status;
import com.juaracoding.base.BaseTest;
import com.juaracoding.pages.CartPage;
import com.juaracoding.pages.CheckoutPage;
import com.juaracoding.pages.InventoryPage;
import com.juaracoding.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * CheckoutTest – Skenario pengujian Fitur 3: Checkout (Proses Pembelian)
 *
 * ✅ TC-CHECKOUT-01 : Full flow 2 produk → "Thank you for your order!"
 * ❌ TC-CHECKOUT-02 : First Name kosong  → error "First Name is required"
 * ❌ TC-CHECKOUT-03 : Postal Code kosong → error "Postal Code is required"
 * ✅ TC-CHECKOUT-04 : Full flow 3 produk → "Thank you for your order!"
 *
 * Catatan penting tentang addToCartByIndex:
 *   Setiap kali item di-add, daftar tombol "add-to-cart" berkurang 1.
 *   Oleh karena itu kita selalu gunakan index 0 untuk item berikutnya.
 */
public class CheckoutTest extends BaseTest {

    private static final String VALID_USERNAME = "standard_user";
    private static final String VALID_PASSWORD = "secret_sauce";

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeTest() {
        // BaseTest.setUp() sudah membuka browser dan navigasi ke BASE_URL.
        // Di sini kita hanya perlu login.
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login(VALID_USERNAME, VALID_PASSWORD);

        InventoryPage inventoryPage = new InventoryPage(getDriver());
        Assert.assertEquals(inventoryPage.getPageHeaderText(), "Products",
                "Precondition gagal: tidak berhasil login sebelum test Checkout.");
    }

    // ═════════════════════════════════════════════════════════════════════════
    // TC-CHECKOUT-01 | Positif: Full checkout flow dengan 2 produk
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * TC-CHECKOUT-01 | Positif: Alur checkout lengkap – 2 produk.
     *
     * Langkah:
     *  1. Tambah produk ke-1 (index 0) → tunggu DOM update
     *  2. Tambah produk ke-2 (index 0 lagi, karena list sudah bergeser)
     *  3. Verifikasi badge = 2
     *  4. Buka Cart → verifikasi 2 item
     *  5. Checkout → isi data → Overview → Finish
     *  6. Verifikasi "Thank you for your order!"
     */
    @Test(groups = {"checkout", "smoke"}, priority = 1,
            description = "Alur checkout lengkap: 2 produk, isi data, selesaikan pembelian")
    public void testCheckoutFullFlow() {
        getExtentTest().assignCategory("Checkout").assignAuthor("Rachman Perayoga");
        getExtentTest().log(Status.INFO,
                "TC-CHECKOUT-01: Memulai full checkout flow dengan 2 produk");

        InventoryPage inventoryPage = new InventoryPage(getDriver());

        // Tambah produk ke-1
        getExtentTest().log(Status.INFO, "Menambahkan produk ke-1 ke keranjang");
        inventoryPage.addToCartByIndex(0);

        // Tambah produk ke-2 (index 0 karena list sudah bergeser)
        getExtentTest().log(Status.INFO, "Menambahkan produk ke-2 ke keranjang");
        inventoryPage.addToCartByIndex(0);

        int badge = inventoryPage.getCartBadgeCount();
        getExtentTest().log(Status.INFO, "Badge keranjang: " + badge);
        Assert.assertEquals(badge, 2, "[FAIL] Badge seharusnya 2, actual: " + badge);

        // Buka Cart
        getExtentTest().log(Status.INFO, "Membuka halaman Cart");
        inventoryPage.goToCart();

        CartPage cartPage = new CartPage(getDriver());
        Assert.assertTrue(cartPage.isOnCartPage(),
                "[FAIL] Tidak di halaman Cart. URL: " + getDriver().getCurrentUrl());

        int itemCount = cartPage.getCartItemCount();
        getExtentTest().log(Status.INFO, "Item di Cart: " + itemCount);
        Assert.assertEquals(itemCount, 2, "[FAIL] Seharusnya 2 item di Cart, actual: " + itemCount);

        // Checkout Step 1
        getExtentTest().log(Status.INFO, "Klik Checkout");
        cartPage.clickCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(getDriver());
        Assert.assertTrue(checkoutPage.isOnStepOnePage(),
                "[FAIL] Tidak di halaman Checkout Step 1.");

        getExtentTest().log(Status.INFO, "Mengisi data: Rachman Perayoga, 40115");
        checkoutPage.fillShippingInfo("Rachman", "Perayoga", "40115");
        checkoutPage.clickContinue();

        // Checkout Step 2 – Overview
        Assert.assertTrue(checkoutPage.isOnStepTwoPage(),
                "[FAIL] Tidak di halaman Checkout Overview.");

        String overviewHeader = checkoutPage.getOverviewHeaderText();
        getExtentTest().log(Status.INFO, "Header Overview: '" + overviewHeader + "'");
        Assert.assertTrue(overviewHeader.contains("Checkout: Overview"),
                "[FAIL] Header Overview tidak sesuai. Actual: " + overviewHeader);

        String totalLabel = checkoutPage.getSummaryTotal();
        getExtentTest().log(Status.INFO, "Total: " + totalLabel);

        // Finish
        getExtentTest().log(Status.INFO, "Klik Finish");
        checkoutPage.clickFinish();

        Assert.assertTrue(checkoutPage.isOnCompletePage(),
                "[FAIL] Tidak di halaman Checkout Complete.");

        String successMsg = checkoutPage.getCompleteHeaderText();
        getExtentTest().log(Status.INFO, "Pesan sukses: '" + successMsg + "'");
        Assert.assertEquals(successMsg, "Thank you for your order!",
                "[FAIL] Pesan sukses tidak sesuai. Actual: " + successMsg);

        getExtentTest().log(Status.PASS, "Checkout berhasil! Pesan: '" + successMsg + "'");
    }

    // ═════════════════════════════════════════════════════════════════════════
    // TC-CHECKOUT-02 | Negatif: First Name kosong
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * TC-CHECKOUT-02 | Negatif: Checkout gagal saat First Name dikosongkan.
     * Verifikasi: Pesan "First Name is required" muncul di Step 1.
     */
    @Test(groups = {"checkout", "regression"}, priority = 2,
            description = "Checkout gagal saat First Name dikosongkan")
    public void testCheckoutEmptyFirstName() {
        getExtentTest().assignCategory("Checkout").assignAuthor("Rachman Perayoga");
        getExtentTest().log(Status.INFO, "TC-CHECKOUT-02: First Name kosong");

        InventoryPage inventoryPage = new InventoryPage(getDriver());
        inventoryPage.addToCartByIndex(0);
        inventoryPage.goToCart();

        CartPage cartPage = new CartPage(getDriver());
        cartPage.clickCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(getDriver());
        getExtentTest().log(Status.INFO, "Mengisi Last Name dan Postal Code, First Name dikosongkan");
        checkoutPage.fillShippingInfo("", "Perayoga", "40115");
        checkoutPage.clickContinue();

        String errorMsg = checkoutPage.getStepOneErrorMessage();
        getExtentTest().log(Status.INFO, "Pesan error: '" + errorMsg + "'");

        Assert.assertTrue(errorMsg.contains("First Name is required"),
                "[FAIL] Pesan error tidak sesuai. Actual: " + errorMsg);
        Assert.assertTrue(checkoutPage.isOnStepOnePage(),
                "[FAIL] Pengguna tidak seharusnya berpindah dari Step 1.");

        getExtentTest().log(Status.PASS,
                "Checkout ditolak dengan benar. Pesan: '" + errorMsg + "'");
    }

    // ═════════════════════════════════════════════════════════════════════════
    // TC-CHECKOUT-03 | Negatif: Postal Code kosong
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * TC-CHECKOUT-03 | Negatif: Checkout gagal saat Postal Code dikosongkan.
     * Verifikasi: Pesan "Postal Code is required" muncul di Step 1.
     */
    @Test(groups = {"checkout", "regression"}, priority = 3,
            description = "Checkout gagal saat Postal Code dikosongkan")
    public void testCheckoutEmptyPostalCode() {
        getExtentTest().assignCategory("Checkout").assignAuthor("Rachman Perayoga");
        getExtentTest().log(Status.INFO, "TC-CHECKOUT-03: Postal Code kosong");

        InventoryPage inventoryPage = new InventoryPage(getDriver());
        inventoryPage.addToCartByIndex(0);
        inventoryPage.goToCart();

        CartPage cartPage = new CartPage(getDriver());
        cartPage.clickCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(getDriver());
        getExtentTest().log(Status.INFO, "Mengisi First Name dan Last Name, Postal Code dikosongkan");
        checkoutPage.fillShippingInfo("Rachman", "Perayoga", "");
        checkoutPage.clickContinue();

        String errorMsg = checkoutPage.getStepOneErrorMessage();
        getExtentTest().log(Status.INFO, "Pesan error: '" + errorMsg + "'");

        Assert.assertTrue(errorMsg.contains("Postal Code is required"),
                "[FAIL] Pesan error tidak sesuai. Actual: " + errorMsg);
        Assert.assertTrue(checkoutPage.isOnStepOnePage(),
                "[FAIL] Pengguna tidak seharusnya berpindah dari Step 1.");

        getExtentTest().log(Status.PASS,
                "Checkout ditolak dengan benar. Pesan: '" + errorMsg + "'");
    }

    // ═════════════════════════════════════════════════════════════════════════
    // TC-CHECKOUT-04 | Positif: Full checkout flow dengan 3 produk
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * TC-CHECKOUT-04 | Positif: Checkout berhasil dengan 3 produk.
     * Verifikasi: Badge = 3, Cart = 3 item, pesan sukses tampil.
     */
    @Test(groups = {"checkout", "regression"}, priority = 4,
            description = "Checkout berhasil dengan 3 produk berbeda")
    public void testCheckoutWithThreeProducts() {
        getExtentTest().assignCategory("Checkout").assignAuthor("Rachman Perayoga");
        getExtentTest().log(Status.INFO, "TC-CHECKOUT-04: Full checkout dengan 3 produk");

        InventoryPage inventoryPage = new InventoryPage(getDriver());

        // Selalu gunakan index 0 karena list bergeser setiap kali item di-add
        getExtentTest().log(Status.INFO, "Menambahkan 3 produk ke keranjang");
        inventoryPage.addToCartByIndex(0);
        inventoryPage.addToCartByIndex(0);
        inventoryPage.addToCartByIndex(0);

        int badge = inventoryPage.getCartBadgeCount();
        getExtentTest().log(Status.INFO, "Badge keranjang: " + badge);
        Assert.assertEquals(badge, 3, "[FAIL] Badge seharusnya 3, actual: " + badge);

        inventoryPage.goToCart();
        CartPage cartPage = new CartPage(getDriver());
        Assert.assertEquals(cartPage.getCartItemCount(), 3,
                "[FAIL] Seharusnya 3 item di Cart.");

        cartPage.clickCheckout();
        CheckoutPage checkoutPage = new CheckoutPage(getDriver());
        checkoutPage.fillShippingInfo("Rachman", "Perayoga", "40115");
        checkoutPage.clickContinue();
        checkoutPage.clickFinish();

        String successMsg = checkoutPage.getCompleteHeaderText();
        getExtentTest().log(Status.INFO, "Pesan sukses: '" + successMsg + "'");
        Assert.assertEquals(successMsg, "Thank you for your order!",
                "[FAIL] Pesan sukses tidak sesuai. Actual: " + successMsg);

        getExtentTest().log(Status.PASS,
                "Checkout 3 produk berhasil! Pesan: '" + successMsg + "'");
    }
}
