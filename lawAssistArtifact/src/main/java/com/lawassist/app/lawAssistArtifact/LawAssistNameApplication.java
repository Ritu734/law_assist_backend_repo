package com.lawassist.app.lawAssistArtifact;
import org.springframework.scheduling.annotation.EnableScheduling;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

@SpringBootApplication
@EnableScheduling
public class LawAssistNameApplication {

	public static void main(String[] args) {
		SpringApplication.run(LawAssistNameApplication.class, args);
	}

}
