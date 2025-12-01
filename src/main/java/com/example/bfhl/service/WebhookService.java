package com.example.bfhl.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class WebhookService {

    RestTemplate rest = new RestTemplate();

    public void start() {

        System.out.println("STEP 1: Calling generateWebhook API...");

        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> body = Map.of(
                "name", "Anjani Gopaiah",
                "regNo", "22BCE9692",
                "email", "anjanigopaiahgali@gmail.com"
        );

        ResponseEntity<Map> response = rest.postForEntity(url, body, Map.class);

        String webhook = (String) response.getBody().get("webhook");
        String token = (String) response.getBody().get("accessToken");

        System.out.println("Webhook: " + webhook);
        System.out.println("Token: " + token);

        int lastTwo = Integer.parseInt("22BCE9692".substring(7));

        String sql = (lastTwo % 2 == 1) ? solveQ1() : solveQ2();

        System.out.println("Your SQL: " + sql);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> result = Map.of("finalQuery", sql);
        HttpEntity<Map<String, String>> submitReq = new HttpEntity<>(result, headers);

        ResponseEntity<String> finalResp = rest.postForEntity(webhook, submitReq, String.class);

        System.out.println("Submission Response: " + finalResp.getBody());
    }
    private String solveQ1(){
        return "";
    }
    private String solveQ2() {
    return "SELECT d.DEPARTMENT_NAME, " +
           "AVG(TIMESTAMPDIFF(YEAR, e.DOB, CURRENT_DATE)) AS AVERAGE_AGE, " +
           "GROUP_CONCAT(CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) ORDER BY e.FIRST_NAME LIMIT 10 SEPARATOR ', ') AS EMPLOYEE_LIST " +
           "FROM PAYMENTS p " +
           "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
           "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
           "WHERE p.AMOUNT > 70000 " +
           "GROUP BY d.DEPARTMENT_ID, d.DEPARTMENT_NAME " +
           "ORDER BY d.DEPARTMENT_ID DESC;";
}

}
