package cafe.management.web;

import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CafeWebConfiguration {
    @Bean
    WebServerFactoryCustomizer<TomcatServletWebServerFactory> portCustomizer(ServerProperties serverProperties) {
        return factory -> {
            if (serverProperties.getPort() == null) {
                String port = System.getenv("PORT");
                if (port != null && !port.trim().isEmpty()) {
                    factory.setPort(Integer.parseInt(port));
                }
            }
        };
    }
}
