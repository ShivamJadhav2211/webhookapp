package com.example.webhookapp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class WebhookappApplication implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(WebhookappApplication.class, args);
	}

	@Override
	public void run(String... args) {

		try {
			RestTemplate restTemplate = new RestTemplate();


			String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

			Map<String, String> request = new HashMap<>();
			request.put("name", "John doe");
			request.put("regNo", "Reg12347");
			request.put("email", "john@example.com");

			ResponseEntity<Map> response =
					restTemplate.postForEntity(url, request, Map.class);

			String webhookUrl = (String) response.getBody().get("webhook");
			String accessToken = (String) response.getBody().get("accessToken");

			System.out.println("Webhook URL: " + webhookUrl);
			System.out.println("Token: " + accessToken);


			String finalQuery =
					"SELECT p.AMOUNT AS SALARY, " +
							"CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
							"TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
							"d.DEPARTMENT_NAME " +
							"FROM PAYMENTS p " +
							"JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
							"JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
							"WHERE DAY(p.PAYMENT_TIME) <> 1 " +
							"AND p.AMOUNT = (" +
							"   SELECT MAX(AMOUNT) FROM PAYMENTS WHERE DAY(PAYMENT_TIME) <> 1" +
							")";


			HttpHeaders headers = new HttpHeaders();
			headers.set("Authorization", "Bearer " + accessToken);
			headers.setContentType(MediaType.APPLICATION_JSON);


			Map<String, String> body = new HashMap<>();
			body.put("finalQuery", finalQuery);

			HttpEntity<Map<String, String>> entity =
					new HttpEntity<>(body, headers);


			ResponseEntity<String> result =
					restTemplate.postForEntity(
							"https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA",
							entity,
							String.class
					);

			System.out.println("Response: " + result.getStatusCode());
			System.out.println("Response Body: " + result.getBody());

			System.out.println(" DONE SUCCESSFULLY");

		} catch (Exception e) {
			System.out.println(" ERROR:");
			e.printStackTrace();
		}
	}
}