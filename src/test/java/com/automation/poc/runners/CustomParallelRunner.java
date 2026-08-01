package com.automation.poc.runners;

import com.automation.poc.utils.DriverManager;
import io.cucumber.core.cli.Main;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CustomParallelRunner {
    private static final Logger logger = LoggerFactory.getLogger(CustomParallelRunner.class);

    public static void main(String[] args) {
        // Read System Properties passed via CLI (Defaults supplied)
        String tags = System.getProperty("tags", "@smoke");
        String[] browsers = System.getProperty("browsers", "chrome,firefox").split(",");
        int maxThreads = Integer.parseInt(System.getProperty("threads", "4"));

        logger.info("Initializing Execution Matrix | Tags: {} | Browsers: {} | Max Threads: {}", tags, Arrays.toString(browsers), maxThreads);

        ExecutorService executor = Executors.newFixedThreadPool(maxThreads);
        List<CompletableFuture<Byte>> futures = new ArrayList<>();

        for (String browser : browsers) {
            String cleanBrowser = browser.trim().toLowerCase();

            CompletableFuture<Byte> task = CompletableFuture.supplyAsync(() -> {
                try {
                    // Set ThreadLocal Browser for this execution thread
                    DriverManager.setBrowser(cleanBrowser);
                    logger.info("Starting execution for browser [{}] on thread [{}]", cleanBrowser, Thread.currentThread().getName());

                    // Invoke Native Cucumber CLI
                    String[] cucumberArgs = new String[]{
                            "--glue", "com.automation.poc.stepdefinitions",
                            "--glue", "com.automation.poc.hooks",
                            "--tags", tags,
                            "--plugin", "pretty",
                            "--plugin", "html:target/cucumber-reports/" + cleanBrowser + "-report.html",
                            "src/test/resources/features"
                    };

                    return Main.run(cucumberArgs, Thread.currentThread().getContextClassLoader());
                } finally {
                    DriverManager.quitDriver();
                }
            }, executor);

            futures.add(task);
        }

        // Wait for all browser threads to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        executor.shutdown();

        // System exit with status code (0 = success)
        boolean hasFailures = futures.stream().anyMatch(f -> f.join() != 0);
        System.exit(hasFailures ? 1 : 0);
    }
}