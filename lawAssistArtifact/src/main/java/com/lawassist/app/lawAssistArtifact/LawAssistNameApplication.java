package com.lawassist.app.lawAssistArtifact;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

@SpringBootApplication(exclude = {
		org.springframework.cloud.function.context.config.ContextFunctionCatalogAutoConfiguration.class
})
@EnableScheduling
@EntityScan(basePackages = "com.lawassist.app.lawAssistArtifact.models")
@EnableJpaRepositories(basePackages = "com.lawassist.app.lawAssistArtifact.repository")
public class LawAssistNameApplication {

	public static void main(String[] args) {
		SpringApplication.run(LawAssistNameApplication.class, args);
	}

}
