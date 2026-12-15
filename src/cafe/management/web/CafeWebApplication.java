package cafe.management.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.theme.lumo.Lumo;

@SpringBootApplication(scanBasePackages = {"cafe.management.web"})
@Theme(value = "cafe", variant = Lumo.DARK)
public class CafeWebApplication implements AppShellConfigurator {
    public static void main(String[] args) {
        SpringApplication.run(CafeWebApplication.class, args);
    }
}
