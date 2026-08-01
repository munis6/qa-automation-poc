package com.automation.poc.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Verifier utility for soft checks.
 * Logs pass/fail results without throwing exceptions,
 * so test execution continues even if a check fails.
 */
public class Verifier {
    private static final Logger logger = LoggerFactory.getLogger(Verifier.class);

    /**
     * Verify a condition for a given element name.
     * @param elementName descriptive name of the element
     * @param condition   true if verification passed, false otherwise
     */
    public static void verify(String elementName, boolean condition) {
        if (condition) {
            logger.info("✅ {} verification passed", elementName);
        } else {
            logger.error("❌ {} verification failed", elementName);
        }
    }
}
