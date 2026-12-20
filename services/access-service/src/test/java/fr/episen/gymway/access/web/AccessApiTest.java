package fr.episen.gymway.access.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:accessapitest;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class AccessApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void qrCodeLifecycle() throws Exception {
        UUID user = UUID.randomUUID();

        String json = mvc.perform(post("/qrcodes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":\"" + user + "\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.expiresAt").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(json, "$.token");

        mvc.perform(post("/qrcodes/verify").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"" + token + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(user.toString()));

        mvc.perform(post("/qrcodes/verify").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"faux\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("QR_INVALID"));
    }

    @Test
    void passageIsIdempotentOnScanId() throws Exception {
        String body = """
            {"scanId":"%s","userId":"%s","gymId":"%s","scannerId":"entree-1",
             "result":"DENIED","reason":"NO_CURRENT_BOOKING","at":"2026-12-17T10:00:00+01:00"}
            """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());

        mvc.perform(post("/passages").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/passages").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk());
        mvc.perform(get("/passages"))
                .andExpect(status().isOk());
    }

    @Test
    void invalidBodyReturnsErrorFormat() throws Exception {
        mvc.perform(post("/passages").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }
}