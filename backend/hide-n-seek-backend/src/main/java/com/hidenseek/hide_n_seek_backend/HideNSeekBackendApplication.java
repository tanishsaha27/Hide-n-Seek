package com.hidenseek.hide_n_seek_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
public class HideNSeekBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(HideNSeekBackendApplication.class, args);
	}

}
