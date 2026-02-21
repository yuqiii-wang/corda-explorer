package net.corda.explorer.application;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "net.corda.explorer")
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
