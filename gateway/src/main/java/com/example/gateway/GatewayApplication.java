package com.example.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.filter.TokenRelayFilterFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.web.servlet.function.RouterFunctions.route;

@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    // create another route for the contents of the 
    // CDN / react / vue / etc
    // we want this route to be considered LAST, because it's got a greedy path
    // match that will match ALL requests if given a chance. let others try
    // to match more particular requests first.
    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    RouterFunction<ServerResponse> cdnRoute() {
        return route()
                .GET("/**", http())
                .before(BeforeFilterFunctions.uri("http://my.cdn.com"))
                .build();
    }


    // create one router for api
    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    RouterFunction<ServerResponse> apiRouter() {
        return route()
                .GET("/api/**", http())
                .filter(TokenRelayFilterFunctions.tokenRelay("spring"))
                .before(BeforeFilterFunctions.rewritePath("/api", "/"))
                .before(BeforeFilterFunctions.uri("http://localhost:8082"))
                .build();
    }

}
