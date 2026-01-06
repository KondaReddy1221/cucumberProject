package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Simple static logging helper to mirror the project's previous Log usage.
 * Delegates to Log4j2.
 */
public class Log {

    private static final Logger logger = LogManager.getLogger(Log.class);

    private Log() { /* utility class */ }

    public static void info(String message) {
        logger.info(message);
    }

    public static void debug(String message) {
        logger.debug(message);
    }

    public static void warn(String message) {
        logger.warn(message);
    }

    public static void error(String message) {
        logger.error(message);
    }

    public static void error(String message, Throwable t) {
        logger.error(message, t);
    }
}

