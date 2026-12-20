package com.novatec.apisolicitudes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ApiSolicitudesApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApiSolicitudesApplication.class, args);
	}

}
