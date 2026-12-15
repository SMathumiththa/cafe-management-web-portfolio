package cafe.management.web;

import dao.tables;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class CafeSchemaInitializer implements ApplicationRunner {
    @Override
    public void run(ApplicationArguments arguments) throws Exception {
        tables.initializeSchema();
    }
}
