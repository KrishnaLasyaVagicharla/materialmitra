package com.materialmitra;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAccessTest {

    @Autowired private MockMvc mockMvc;

    private static final String LISTING_JSON = """
            {"category":"WOOD","title":"Test","quantity":10,"unit":"KG",
             "conditionGrade":"GOOD","location":"Guntur"}""";

    @Test
    void noTokenGets401() throws Exception {
        mockMvc.perform(get("/api/listings")).andExpect(status().isUnauthorized());
    }

    @Test
    void buyerCannotCreateListing() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .with(user("someone@test.com").roles("BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LISTING_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void supplierCannotUseVerifierEndpoints() throws Exception {
        mockMvc.perform(get("/api/verifier/disputes")
                        .with(user("someone@test.com").roles("SUPPLIER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void buyerCannotAcceptRequests() throws Exception {
        mockMvc.perform(post("/api/requests/1/accept")
                        .with(user("someone@test.com").roles("BUYER")))
                .andExpect(status().isForbidden());
    }
}