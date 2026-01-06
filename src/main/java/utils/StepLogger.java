package utils;

import org.openqa.selenium.WebDriver;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Lightweight helper to log step entry/exit and exceptions with driver/test context.
 */
public final class StepLogger {

    private StepLogger() { }

    private static String ts() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
    }

    public static void enterStep(String stepName, WebDriver driver) {
        try {
            String driverInfo = (driver == null) ? "driver=null" : "driver=" + driver.getClass().getSimpleName();
            Log.info("[STEP START] " + stepName + " @ " + ts() + " => " + driverInfo + " email=" + TestData.getLastEmail());
        } catch (Exception e) {
            // ensure logging never throws
            Log.warn("[STEP START] " + stepName + " @ " + ts() + " (failed to get driver info) ");
        }
    }

    public static void exitStep(String stepName) {
        try {
            Log.info("[STEP END] " + stepName + " @ " + ts());
        } catch (Exception e) {
            Log.warn("[STEP END] " + stepName + " @ " + ts() + " (logging failed)");
        }
    }

    public static void logException(String stepName, Throwable t, WebDriver driver) {
        try {
            String driverInfo = (driver == null) ? "driver=null" : "driver=" + driver.getClass().getSimpleName();
            Log.error("[STEP EXCEPTION] " + stepName + " @ " + ts() + " => " + driverInfo + " message=" + t.getMessage());
        } catch (Exception e) {
            Log.error("[STEP EXCEPTION] " + stepName + " @ " + ts() + " (failed to log exception)", t);
        }
    }
}

