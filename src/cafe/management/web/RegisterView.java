package cafe.management.web;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

@Route("register")
public class RegisterView extends VerticalLayout {
    private static final Logger LOGGER = LoggerFactory.getLogger(RegisterView.class);
    private final CafeUserService users;
    private final TextField name = new TextField("Full name");
    private final EmailField email = new EmailField("Email");
    private final TextField mobile = new TextField("Mobile number");
    private final TextArea address = new TextArea("Address");
    private final PasswordField password = new PasswordField("Password");
    private final ComboBox<String> securityQuestion = new ComboBox<>("Security question");
    private final TextField answer = new TextField("Security answer");

    @Autowired
    public RegisterView(CafeUserService users) {
        this.users = users;
        addClassName("auth-page");
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        VerticalLayout card = new VerticalLayout();
        card.addClassName("auth-card");
        card.setMaxWidth("480px");
        card.setWidthFull();
        card.setPadding(true);
        card.setSpacing(true);

        H1 title = new H1("Create your account");
        Paragraph subtitle = new Paragraph("Your account is ready to use after registration.");
        name.setWidthFull();
        name.setMaxLength(200);
        email.setWidthFull();
        email.setMaxLength(200);
        mobile.setWidthFull();
        mobile.setMaxLength(20);
        address.setWidthFull();
        address.setMaxLength(200);
        password.setWidthFull();
        password.setRevealButtonVisible(true);
        securityQuestion.setItems(
                "What was the name of your first school?",
                "What is your favorite food?",
                "What city were you born in?");
        securityQuestion.setWidthFull();
        answer.setWidthFull();
        answer.setMaxLength(200);

        Button create = new Button("Create account", event -> register());
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        create.setWidthFull();
        Button back = new Button("Back to sign in", event -> getUI().ifPresent(
                ui -> ui.navigate(LoginView.class)));
        back.setWidthFull();
        Anchor home = new Anchor("/", "Brew & Bean");
        home.addClassName("auth-brand");
        card.add(home, title, subtitle, name, email, mobile, address, password,
                securityQuestion, answer, create, back);
        add(card);
    }

    private void register() {
        if (name.isEmpty() || email.isEmpty() || email.isInvalid()
                || mobile.isEmpty() || address.isEmpty()
                || password.isEmpty() || securityQuestion.isEmpty() || answer.isEmpty()) {
            Notification.show("Complete every field with a valid email address before creating your account.");
            return;
        }
        if (password.getValue().length() < 8) {
            Notification.show("Use a password with at least 8 characters.");
            return;
        }
        try {
            users.register(name.getValue(), email.getValue(), mobile.getValue(),
                    address.getValue(), password.getValue(), securityQuestion.getValue(),
                    answer.getValue());
            Notification.show("Account created. You can now sign in.");
            getUI().ifPresent(ui -> ui.navigate(LoginView.class));
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                Notification.show("An account already uses that email address.");
            } else {
                LOGGER.error("Cafe account registration failed.", ex);
                Notification.show("Account creation failed because the database is unavailable.");
            }
        }
    }
}
