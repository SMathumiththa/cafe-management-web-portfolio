package cafe.management.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"cafe.management.web"})
public class CafeWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(CafeWebApplication.class, args);
    }
}
