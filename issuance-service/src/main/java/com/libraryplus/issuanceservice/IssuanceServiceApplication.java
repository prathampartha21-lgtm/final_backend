package com.libraryplus.issuanceservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients	
@SpringBootApplication
public class IssuanceServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(IssuanceServiceApplication.class, args);
	}

}
