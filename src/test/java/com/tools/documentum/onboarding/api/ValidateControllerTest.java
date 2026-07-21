package com.tools.documentum.onboarding.api;

//import com.fasterxml.jackson.databind.ObjectMapper;
import com.tools.documentum.onboarding.dto.ApplicationDefinition;
import com.tools.documentum.onboarding.dto.ValidateResponse;
import com.tools.documentum.onboarding.service.ValidationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ValidateController.class)
public class ValidateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ValidationService validationService;

    @Test
    public void testValidateSuccess() throws Exception {
        ValidateResponse mockResponse = new ValidateResponse();
        mockResponse.valid = true;
        mockResponse.plan = new ApplicationDefinition();
        mockResponse.errors = Collections.emptyList();

        when(validationService.validate(any(ApplicationDefinition.class))).thenReturn(mockResponse);

        String validJson = "{\"version\": \"1.0\", \"cabinet\": {\"name\": \"TRACS\"}}";

        mockMvc.perform(post("/api/v1/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(validJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true));
    }

    @Test
    public void testValidateInvalidJson() throws Exception {
        String invalidJson = "{\"version\": \"1.0\", \"cabinet\": { name: \"TRACS\""; // Missing closing brackets and
                                                                                      // quotes

        mockMvc.perform(post("/api/v1/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.errors[0]").value(org.hamcrest.Matchers.containsString("Invalid JSON format")));
    }
}
