
package com.benyse.scholarshipportal;

import java.awt.Desktop;
import java.net.URI;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.beans.factory.annotation.Value;

@SpringBootApplication
public class ScholarshipPortalApplication {

    @Value("${app.startup-page:/officer/dashboard}")
    private String startupPage;

    public static void main(String[] args) {
        SpringApplication.run(ScholarshipPortalApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void openBrowser() {

        String url = "http://localhost:8081" + startupPage;

        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
                System.out.println("Browser opened: " + url);
            } else {
                System.out.println("Open this URL manually: " + url);
            }

        } catch (Exception e) {
            System.out.println("Could not open browser: " + e.getMessage());
        }
    }
}
