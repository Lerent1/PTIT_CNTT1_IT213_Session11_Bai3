package com.rikkei.ss11.b3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("=================================================");
        System.out.println("   SLF4J MDC OPENTELEMETRY TRACEID INTEGRATION - BÀI 3 (SS11)");
        System.out.println("=================================================");
    }
}
