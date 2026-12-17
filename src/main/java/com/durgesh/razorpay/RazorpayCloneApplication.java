package com.durgesh.razorpay;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class RazorpayCloneApplication {

    public static void main(String[] args) {
        SpringApplication.run(RazorpayCloneApplication.class, args);
    }

}
