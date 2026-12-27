package com.tomato.tomato_live;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TomatoLiveApplication {
	public static void main(String[] args) {
		String dbPassword = System.getenv("DB_PASSWORD");

		System.out.println("DB password length = " +
		        (dbPassword == null ? -1 : dbPassword.length()));

		System.out.println("Expected password matches = " +
		        "tomato_dev_password".equals(dbPassword));

	    SpringApplication.run(TomatoLiveApplication.class, args);
	}

}
