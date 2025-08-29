package com.example.bfhl.service;

import com.example.bfhl.config.AppProperties;
import com.example.bfhl.dto.GenerateWebhookResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class SqlSubmissionRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SqlSubmissionRunner.class);

    private final WebhookClient client;
    private final AppProperties props;

    public SqlSubmissionRunner(WebhookClient client, AppProperties props) {
        this.client = client;
        this.props = props;
    }

    @Override
    public void run(String... args) throws Exception {
        // 1) Call generateWebhook
        GenerateWebhookResponse resp = client.generate();
        if (resp == null || resp.getWebhook() == null || resp.getAccessToken() == null) {
            throw new IllegalStateException("generateWebhook response missing webhook/accessToken: " + resp);
        }
        log.info("Generated: {}", resp);

        // 2) Determine odd/even based on last two digits of regNo
        String regNoDigits = props.getUser().getRegNo().replaceAll("\D+", "");
        if (regNoDigits.length() < 2) {
            throw new IllegalArgumentException("regNo must contain at least two digits: " + props.getUser().getRegNo());
        }
        String lastTwo = regNoDigits.substring(regNoDigits.length() - 2);
        int num = Integer.parseInt(lastTwo);
        boolean isOdd = (num % 2 == 1);
        String sqlPath = isOdd ? "sql/question1.sql" : "sql/question2.sql";
        log.info("regNo last-two-digits={}, -> using {}", lastTwo, sqlPath);

        // 3) Load SQL from classpath
        String sql = readClasspath(sqlPath).trim();
        if (sql.isEmpty()) {
            throw new IllegalStateException("SQL file " + sqlPath + " is empty. Put your final SQL in this file.");
        }
        log.info("Loaded SQL ({} chars).", sql.length());

        // Store artifacts
        Path artifactsDir = Path.of("target", "run-artifacts");
        Files.createDirectories(artifactsDir);
        Files.writeString(artifactsDir.resolve("final_sql_used.sql"), sql, StandardCharsets.UTF_8);
        Files.writeString(artifactsDir.resolve("webhook.txt"),
                "webhook=" + resp.getWebhook() + System.lineSeparator() +
                        "token=" + resp.getAccessToken(),
                StandardCharsets.UTF_8
        );

        // 4) Submit
        String payload = "{\"finalQuery\": " + jsonString(sql) + "}";
        String submissionResponse = client.submitFinalQuery(resp.getWebhook(), resp.getAccessToken(), payload);
        Files.writeString(artifactsDir.resolve("submission_response.json"),
                submissionResponse == null ? "" : submissionResponse, StandardCharsets.UTF_8);
        log.info("Submission response: {}", submissionResponse);
    }

    private static String readClasspath(String path) throws IOException {
        ClassPathResource res = new ClassPathResource(path);
        byte[] bytes = res.getInputStream().readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static String jsonString(String s) {
        // very small JSON string escaper for our payload
        StringBuilder sb = new StringBuilder();
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        sb.append('"');
        return sb.toString();
    }
}
