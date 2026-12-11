package org.clean.web.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    private OpenAPI apiInfo() {
        return new OpenAPI().info(
                new Info().title("xxx").description("xxx desc").version("1.0")
        );
    }

}
