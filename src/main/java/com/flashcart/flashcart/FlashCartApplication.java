package com.flashcart.flashcart;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableScheduling
public class FlashCartApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlashCartApplication.class, args);
    }

}
