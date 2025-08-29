package com.example.bfhl.service;

import com.example.bfhl.config.AppProperties;
import com.example.bfhl.dto.GenerateWebhookRequest;
import com.example.bfhl.dto.GenerateWebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Component
public class WebhookClient {

    private static final Logger log = LoggerFactory.getLogger(WebhookClient.class);

    private final RestTemplate restTemplate;
    private final AppProperties props;

    public WebhookClient(RestTemplate restTemplate, AppProperties props) {
        this.restTemplate = restTemplate;
        this.props = props;
    }

    public GenerateWebhookResponse generate() {
        String url = props.getEndpoints().getGenerate();
        GenerateWebhookRequest body = new GenerateWebhookRequest(
                props.getUser().getName(),
                props.getUser().getRegNo(),
                props.getUser().getEmail()
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<GenerateWebhookRequest> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<GenerateWebhookResponse> resp =
                    restTemplate.exchange(url, HttpMethod.POST, entity, GenerateWebhookResponse.class);
            return resp.getBody();
        } catch (HttpStatusCodeException ex) {
            log.error("generateWebhook failed: status={} body={}", ex.getStatusCode(), ex.getResponseBodyAsString());
            throw ex;
        }
    }

    public String submitFinalQuery(String webhookUrl, String accessToken, String finalQueryJson) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        if (accessToken != null && !accessToken.isEmpty()) {
            headers.setBearerAuth(accessToken);
        }

        HttpEntity<String> entity = new HttpEntity<>(finalQueryJson, headers);

        try {
            ResponseEntity<String> resp =
                    restTemplate.exchange(webhookUrl, HttpMethod.POST, entity, String.class);
            return resp.getBody();
        } catch (HttpStatusCodeException ex) {
            String body = ex.getResponseBodyAsString();
            throw new RuntimeException("Submission failed: " + ex.getStatusCode() + " " + body, ex);
        }
    }
}
