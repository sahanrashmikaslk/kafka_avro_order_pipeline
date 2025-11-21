package com.orders.consumer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class OrdersConsumerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrdersConsumerServiceApplication.class, args);
    }
}
