package com.poc.taskpoc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan("com.poc.taskpoc.entity")
@EnableJpaRepositories("com.poc.taskpoc.repository")
public class TaskPocApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskPocApplication.class, args);
    }

}
