package edu.school21.storeapi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@SpringBootApplication
public class Application {
    private static final Logger logger = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) {
        if (initConfigFiles()) {
            logger.warn("Some configurations files was initialized. Program will be shutdown. Check configurations before run again.");
            System.exit(0);
        }
        SpringApplication.run(Application.class, args);
    }

    private static boolean initConfigFiles() {
        boolean needRestart = false;

        Path appConfigFile = Paths.get("config/application.properties");
        if (!Files.exists(appConfigFile)) {
            logger.warn("application.properties file not found. Will be initialized new one.");
            try (InputStream appConfigExampleStream = Application.class.getResourceAsStream("/configuration_templates/application.properties.example")) {
                Files.createDirectory(appConfigFile.getParent());
                Files.copy(appConfigExampleStream, appConfigFile);
                logger.warn("application.properties file requires configuration.");
                needRestart = true;
            } catch (Exception e) {
                logger.warn("application.properties file creating error.");
                throw new RuntimeException(e);
            }
        }

        return needRestart;
    }
}
