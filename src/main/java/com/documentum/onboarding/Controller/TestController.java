package com.documentum.onboarding.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/test")
    public String testApp() {
        return "Spring Boot 3.0 Automation Service is Live and Running!";
    }
}