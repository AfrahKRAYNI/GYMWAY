package fr.episen.gymway.bffusager;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class QrCodeControllerTest {

    @Test
    void sendsJwtSubjectAsUserId() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        QrCodeController controller = new QrCodeController(builder, "http://access-service");
        String userId = "8e5d01f8-e140-4ad7-9f19-85773049cbb3";

        server.expect(requestTo("http://access-service/qrcodes"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(content().json("{\"userId\":\"" + userId + "\"}"))
            .andRespond(withSuccess(
                "{\"token\":\"qr-token\",\"expiresAt\":\"2026-12-21T19:43:51Z\"}",
                MediaType.APPLICATION_JSON));

        Jwt jwt = Jwt.withTokenValue("jwt-token")
            .header("alg", "none")
            .subject(userId)
            .issuedAt(Instant.parse("2026-12-21T19:38:51Z"))
            .expiresAt(Instant.parse("2026-12-21T20:38:51Z"))
            .build();

        var response = controller.qrCode(jwt);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isNotNull();
        assertThat(new String(response.getBody())).contains("\"token\":\"qr-token\"");
        server.verify();
    }
}
