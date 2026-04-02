package com.example.bankinterview;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class BankInterviewApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankInterviewApplication.class, args);
    }
}
