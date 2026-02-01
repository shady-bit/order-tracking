package com.track.tracking_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class TrackingServiceApplication {

	public static void main(String[] args) {
		// Use UTC so PostgreSQL accepts the timezone (avoids "Asia/Calcutta" invalid error)
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		SpringApplication.run(TrackingServiceApplication.class, args);
	}

}
