package com.wipro.talentnext.student;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class StudentJpaApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentJpaApiApplication.class, args);
    }
}
