package com.example.http_client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClient;

import static org.springframework.security.oauth2.client.web.ClientAttributes.clientRegistrationId;

@SpringBootApplication
public class HttpClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(HttpClientApplication.class, args);
    }

}

@Controller
@ResponseBody
class HelloController {

    private final RestClient http;

    HelloController(
            RestClient.Builder http, OAuth2AuthorizedClientManager auth2AuthorizedClientManager1) {
        this.http = http
                .requestInterceptor(new OAuth2ClientHttpRequestInterceptor(auth2AuthorizedClientManager1))
                .build();
    }

    @GetMapping("/")
    String hello() {
        return this.http
                .get()
                .uri("http://localhost:8082/hello")
                .attributes(clientRegistrationId("spring"))
                .retrieve()
                .body(String.class);
    }
    /*
    @GetMapping("/")
    String hello() {

        var authentication = SecurityContextHolder
                .getContextHolderStrategy()
                .getContext()
                .getAuthentication();
        if (authentication instanceof OAuth2AuthenticationToken auth2AuthenticationToken) {
            var authorized = this.auth2AuthorizedClientManager
                    .authorize(OAuth2AuthorizeRequest
                            .withClientRegistrationId(auth2AuthenticationToken.getAuthorizedClientRegistrationId())
                            .principal(SecurityContextHolder.getContext().getAuthentication())
                            .build());
            var at = authorized.getAccessToken();
            return this.http
                    .get()
                    .uri("http://localhost:8082/hello")
                    .headers(h -> h.setBearerAuth(at.getTokenValue()))
                    .retrieve()
                    .body(String.class);
        }

        throw new RuntimeException("Not authenticated");

    }

     */
}
