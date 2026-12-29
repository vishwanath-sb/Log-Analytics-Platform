package com.loganalytics.load;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class LoadGeneratorApplication {
    public static void main(String[] args) {
        SpringApplication.run(LoadGeneratorApplication.class, args);
    }
}
