package com.juaracoding.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Singleton utility class untuk menginisialisasi dan mengelola instance ExtentReports.
 * Laporan HTML akan disimpan di folder "reports/" dengan nama file bertanggal.
 */
public class ExtentReportManager {

    private static ExtentReports extentReports;

    private ExtentReportManager() {
        // prevent instantiation
    }

    /**
     * Mengembalikan instance tunggal (singleton) dari ExtentReports.
     * Laporan akan dibuat di direktori "reports/" dengan timestamp pada nama file.
     */
    public static ExtentReports getInstance() {
        if (extentReports == null) {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String reportPath = System.getProperty("user.dir")
                    + "/reports/ExtentReport_" + timestamp + ".html";

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setDocumentTitle("Laporan Pengujian Otomatis – SauceDemo");
            sparkReporter.config().setReportName("SauceDemo Automation Test Report");
            sparkReporter.config().setEncoding("UTF-8");

            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);

            // Informasi sistem
            extentReports.setSystemInfo("Tester", "Rachman Perayoga");
            extentReports.setSystemInfo("Application URL", "https://www.saucedemo.com/");
            extentReports.setSystemInfo("Browser", "Chrome");
            extentReports.setSystemInfo("Environment", "QA");
            extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        }
        return extentReports;
    }

    /**
     * Memaksa flush dan menutup laporan.
     * Harus dipanggil di akhir seluruh suite pengujian.
     */
    public static void flushReports() {
        if (extentReports != null) {
            extentReports.flush();
            extentReports = null; // reset agar bisa dibuat ulang di run berikutnya
        }
    }
}
