package com.example.bfhl.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private User user = new User();
    private Endpoints endpoints = new Endpoints();
    private String fallbackSubmissionUrl;

    public static class User {
        private String name;
        private String regNo;
        private String email;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getRegNo() { return regNo; }
        public void setRegNo(String regNo) { this.regNo = regNo; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }

    public static class Endpoints {
        private String generate;

        public String getGenerate() { return generate; }
        public void setGenerate(String generate) { this.generate = generate; }
    }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Endpoints getEndpoints() { return endpoints; }
    public void setEndpoints(Endpoints endpoints) { this.endpoints = endpoints; }

    public String getFallbackSubmissionUrl() { return fallbackSubmissionUrl; }
    public void setFallbackSubmissionUrl(String fallbackSubmissionUrl) { this.fallbackSubmissionUrl = fallbackSubmissionUrl; }
}
