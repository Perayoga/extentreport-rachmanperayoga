package com.juaracoding.tests;

import com.aventstack.extentreports.Status;
import com.juaracoding.base.BaseTest;
import com.juaracoding.pages.InventoryPage;
import com.juaracoding.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * SortTest – Skenario pengujian Fitur 2: Sort Data (Pengurutan Produk)
 *
 * Sort values pada SauceDemo:
 *   "az"   = Name (A to Z)
 *   "za"   = Name (Z to A)
 *   "lohi" = Price (Low to High)
 *   "hilo" = Price (High to Low)
 */
public class SortTest extends BaseTest {

    private static final String VALID_USERNAME = "standard_user";
    private static final String VALID_PASSWORD = "secret_sauce";

    @BeforeMethod(alwaysRun = true)
    public void loginBeforeTest() {
        // BaseTest.setUp() sudah membuka browser dan navigasi ke BASE_URL.
        LoginPage loginPage = new LoginPage(getDriver());
        loginPage.login(VALID_USERNAME, VALID_PASSWORD);

        InventoryPage inventoryPage = new InventoryPage(getDriver());
        Assert.assertEquals(inventoryPage.getPageHeaderText(), "Products",
                "Precondition gagal: tidak berhasil login sebelum test Sort.");
    }

    // ═════════════════════════════════════════════════════════════════════════
    // TC-SORT-01 | Sort Name (Z to A)
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * TC-SORT-01 | Positif: Sort Name (Z → A).
     * Verifikasi: nama produk pertama ≥ nama produk terakhir (leksikografis descending).
     */
    @Test(groups = {"sort", "smoke"}, priority = 1,
            description = "Sort produk Name Z ke A, verifikasi urutan leksikografis")
    public void testSortNameZToA() {
        getExtentTest().assignCategory("Sort").assignAuthor("Rachman Perayoga");
        getExtentTest().log(Status.INFO, "TC-SORT-01: Sort Name (Z to A)");

        InventoryPage inventoryPage = new InventoryPage(getDriver());

        getExtentTest().log(Status.INFO, "Memilih sort: Name (Z to A)");
        inventoryPage.sortBy("za");

        String first = inventoryPage.getFirstProductName();
        String last  = inventoryPage.getLastProductName();
        getExtentTest().log(Status.INFO, "Produk pertama: '" + first + "' | Terakhir: '" + last + "'");

        Assert.assertTrue(first.compareToIgnoreCase(last) >= 0,
                "[FAIL] Urutan Z→A salah. Pertama: '" + first + "', Terakhir: '" + last + "'");

        getExtentTest().log(Status.PASS, "Sort Z→A OK: '" + first + "' ≥ '" + last + "'");
    }

    // ═════════════════════════════════════════════════════════════════════════
    // TC-SORT-02 | Sort Price (Low to High)
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * TC-SORT-02 | Positif: Sort Price (Low → High).
     * Verifikasi: harga produk pertama ≤ harga produk kedua.
     */
    @Test(groups = {"sort", "smoke"}, priority = 2,
            description = "Sort produk Price Low to High, verifikasi urutan numerik")
    public void testSortPriceLowToHigh() {
        getExtentTest().assignCategory("Sort").assignAuthor("Rachman Perayoga");
        getExtentTest().log(Status.INFO, "TC-SORT-02: Sort Price (Low to High)");

        InventoryPage inventoryPage = new InventoryPage(getDriver());

        getExtentTest().log(Status.INFO, "Memilih sort: Price (Low to High)");
        inventoryPage.sortBy("lohi");

        double first  = inventoryPage.getFirstProductPrice();
        double second = inventoryPage.getSecondProductPrice();
        getExtentTest().log(Status.INFO, "Harga ke-1: $" + first + " | Harga ke-2: $" + second);

        Assert.assertTrue(first <= second,
                "[FAIL] Urutan Low→High salah. Harga[0]: $" + first + " > Harga[1]: $" + second);
        Assert.assertTrue(first > 0, "[FAIL] Harga produk pertama tidak valid: " + first);

        getExtentTest().log(Status.PASS, "Sort Price Low→High OK: $" + first + " ≤ $" + second);
    }

    // ═════════════════════════════════════════════════════════════════════════
    // TC-SORT-03 | Sort Name (A to Z)
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * TC-SORT-03 | Positif: Sort Name (A → Z).
     * Verifikasi: nama produk pertama ≤ nama produk terakhir (leksikografis ascending).
     */
    @Test(groups = {"sort", "regression"}, priority = 3,
            description = "Sort produk Name A ke Z, verifikasi urutan leksikografis")
    public void testSortNameAToZ() {
        getExtentTest().assignCategory("Sort").assignAuthor("Rachman Perayoga");
        getExtentTest().log(Status.INFO, "TC-SORT-03: Sort Name (A to Z)");

        InventoryPage inventoryPage = new InventoryPage(getDriver());

        getExtentTest().log(Status.INFO, "Memilih sort: Name (A to Z)");
        inventoryPage.sortBy("az");

        String first = inventoryPage.getFirstProductName();
        String last  = inventoryPage.getLastProductName();
        getExtentTest().log(Status.INFO, "Produk pertama: '" + first + "' | Terakhir: '" + last + "'");

        Assert.assertTrue(first.compareToIgnoreCase(last) <= 0,
                "[FAIL] Urutan A→Z salah. Pertama: '" + first + "', Terakhir: '" + last + "'");

        getExtentTest().log(Status.PASS, "Sort A→Z OK: '" + first + "' ≤ '" + last + "'");
    }

    // ═════════════════════════════════════════════════════════════════════════
    // TC-SORT-04 | Sort Price (High to Low)
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * TC-SORT-04 | Positif: Sort Price (High → Low).
     * Verifikasi: harga produk pertama ≥ harga produk kedua.
     */
    @Test(groups = {"sort", "regression"}, priority = 4,
            description = "Sort produk Price High to Low, verifikasi urutan numerik")
    public void testSortPriceHighToLow() {
        getExtentTest().assignCategory("Sort").assignAuthor("Rachman Perayoga");
        getExtentTest().log(Status.INFO, "TC-SORT-04: Sort Price (High to Low)");

        InventoryPage inventoryPage = new InventoryPage(getDriver());

        getExtentTest().log(Status.INFO, "Memilih sort: Price (High to Low)");
        inventoryPage.sortBy("hilo");

        double first  = inventoryPage.getFirstProductPrice();
        double second = inventoryPage.getSecondProductPrice();
        getExtentTest().log(Status.INFO, "Harga ke-1: $" + first + " | Harga ke-2: $" + second);

        Assert.assertTrue(first >= second,
                "[FAIL] Urutan High→Low salah. Harga[0]: $" + first + " < Harga[1]: $" + second);

        getExtentTest().log(Status.PASS, "Sort Price High→Low OK: $" + first + " ≥ $" + second);
    }
}
