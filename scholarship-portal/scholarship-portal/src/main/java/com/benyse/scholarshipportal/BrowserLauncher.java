
package com.benyse.scholarshipportal;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class BrowserLauncher implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) throws Exception {

        String url = "http://localhost:8081/login";

        new ProcessBuilder(
            "cmd", "/c", "start", "", "msedge", url
        ).start();
    }
}
