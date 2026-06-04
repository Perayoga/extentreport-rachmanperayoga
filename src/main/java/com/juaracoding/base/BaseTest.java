package com.juaracoding.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.juaracoding.utils.ExtentReportManager;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.Base64;

/**
 * BaseTest – kelas induk untuk seluruh test class.
 *
 * Bertanggung jawab atas:
 *  - Inisialisasi WebDriver (Chrome) via WebDriverManager
 *  - Setup/teardown per metode test
 *  - Inisialisasi dan penyelesaian laporan ExtentReports
 *  - Pengambilan screenshot otomatis saat test GAGAL
 */
public class BaseTest {

    // ThreadLocal agar aman digunakan secara paralel
    protected static ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();
    protected static ThreadLocal<ExtentTest> extentTestThreadLocal = new ThreadLocal<>();

    protected static ExtentReports extentReports;

    // ─── Konstanta konfigurasi ────────────────────────────────────────────────
    protected static final String BASE_URL    = "https://www.saucedemo.com/";
    protected static final int    TIMEOUT_SEC = 10;

    // ─── Suite-level hooks ────────────────────────────────────────────────────

    @BeforeSuite(alwaysRun = true)
    public void initReport() {
        extentReports = ExtentReportManager.getInstance();
        System.out.println("[INFO] ExtentReports diinisialisasi.");
    }

    @AfterSuite(alwaysRun = true)
    public void tearDownReport() {
        ExtentReportManager.flushReports();
        System.out.println("[INFO] Laporan ExtentReports telah ditulis.");
    }

    // ─── Method-level hooks ───────────────────────────────────────────────────

    @BeforeMethod(alwaysRun = true)
    public void setUp(java.lang.reflect.Method method) {
        // Setup ChromeDriver via WebDriverManager
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        // options.addArguments("--headless=new"); // uncomment jika ingin headless
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--remote-allow-origins=*");

        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(TIMEOUT_SEC));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.get(BASE_URL);

        driverThreadLocal.set(driver);

        // Buat node ExtentTest untuk metode ini
        ExtentTest extentTest = extentReports.createTest(method.getName());
        extentTestThreadLocal.set(extentTest);

        System.out.println("[INFO] Memulai test: " + method.getName());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        ExtentTest extentTest = extentTestThreadLocal.get();
        WebDriver driver = driverThreadLocal.get();

        if (result.getStatus() == ITestResult.FAILURE) {
            // Ambil screenshot dan lampirkan ke laporan sebagai Base64
            if (driver != null) {
                String screenshotBase64 = captureScreenshotBase64(driver);
                extentTest.log(Status.FAIL,
                        "Test GAGAL: " + result.getThrowable().getMessage());
                extentTest.addScreenCaptureFromBase64String(screenshotBase64,
                        "Screenshot saat gagal");
            }
        } else if (result.getStatus() == ITestResult.SKIP) {
            extentTest.log(Status.SKIP, "Test di-skip: " + result.getThrowable().getMessage());
        } else {
            extentTest.log(Status.PASS, "Test BERHASIL.");
        }

        // Tutup browser
        if (driver != null) {
            driver.quit();
            driverThreadLocal.remove();
        }
        extentTestThreadLocal.remove();
    }

    // ─── Helper ──────────────────────────────────────────────────────────────

    /**
     * Mengembalikan instance WebDriver aktif untuk thread saat ini.
     */
    public WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    /**
     * Mengembalikan instance ExtentTest aktif untuk thread saat ini.
     */
    public ExtentTest getExtentTest() {
        return extentTestThreadLocal.get();
    }

    /**
     * Mengambil screenshot layar dan mengembalikannya sebagai string Base64.
     */
    private String captureScreenshotBase64(WebDriver driver) {
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            System.err.println("[WARN] Gagal mengambil screenshot: " + e.getMessage());
            return "";
        }
    }
}
