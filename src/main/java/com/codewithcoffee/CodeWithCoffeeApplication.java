package com.codewithcoffee;

import com.codewithcoffee.helper.DotEnvLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CodeWithCoffeeApplication {

	public static void main(String[] args) {
		DotEnvLoader.loadEnv();
		SpringApplication.run(CodeWithCoffeeApplication.class, args);
	}
}
