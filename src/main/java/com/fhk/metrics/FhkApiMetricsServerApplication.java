package com.fhk.metrics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableKafka
@EnableScheduling
public class FhkApiMetricsServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(FhkApiMetricsServerApplication.class, args);
    }

}
