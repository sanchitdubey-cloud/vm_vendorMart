package com.vendormart;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.nio.file.Files;
import java.nio.file.Path;

@SpringBootApplication
public class VmVendorMartApplication {

    public static void main(String[] args) {
        loadDotEnv();
        SpringApplication.run(VmVendorMartApplication.class, args);
    }

    /**
     * Loads key-value pairs from a local `.env` file into JVM system properties
     * before Spring Boot initializes its Environment and MySQL DataSource.
     * Existing OS environment variables take precedence.
     */
    private static void loadDotEnv() {
        Path workingDirEnv = Path.of(".env");
        if (!Files.exists(workingDirEnv)) {
            return;
        }
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMalformed()
                .ignoreIfMissing()
                .load();

        dotenv.entries().forEach(entry -> {
            String key = entry.getKey();
            String value = entry.getValue();
            if (System.getProperty(key) == null && System.getenv(key) == null) {
                System.setProperty(key, value);
            }
        });
    }
}
