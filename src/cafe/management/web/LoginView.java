package cafe.management.web;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import java.sql.SQLException;
import model.user;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Route("login")
public class LoginView extends VerticalLayout {
    private static final Logger LOGGER = LoggerFactory.getLogger(LoginView.class);
    private final CafeUserService users;
    private final EmailField email = new EmailField("Email");
    private final PasswordField password = new PasswordField("Password");

    @Autowired
    public LoginView(CafeUserService users) {
        this.users = users;
        addClassName("auth-page");
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        VerticalLayout card = new VerticalLayout();
        card.addClassName("auth-card");
        card.setMaxWidth("420px");
        card.setWidthFull();
        card.setPadding(true);
        card.setSpacing(true);

        Anchor home = new Anchor("/", "Brew & Bean");
        home.addClassName("auth-brand");
        H1 title = new H1("Welcome back");
        Paragraph subtitle = new Paragraph("Sign in to take orders and manage your bills.");
        email.setWidthFull();
        email.setClearButtonVisible(true);
        password.setWidthFull();
        password.setRevealButtonVisible(true);

        Button signIn = new Button("Sign in", event -> signIn());
        signIn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        signIn.setWidthFull();
        Button createAccount = new Button("Create account", event -> getUI().ifPresent(
                ui -> ui.navigate(RegisterView.class)));
        createAccount.setWidthFull();
        card.add(home, title, subtitle, email, password, signIn, createAccount);
        add(card);
    }

    private void signIn() {
        if (email.isEmpty() || password.isEmpty()) {
            Notification.show("Enter your email and password.");
            return;
        }
        try {
            user account = users.login(email.getValue().trim(), password.getValue());
            if (account == null) {
                Notification.show("Email or password is incorrect, or this account is inactive.");
                return;
            }
            VaadinSession.getCurrent().setAttribute(String.class, account.getEmail());
            getUI().ifPresent(ui -> ui.navigate(PosView.class));
        } catch (SQLException ex) {
            LOGGER.error("Cafe sign-in failed.", ex);
            Notification.show("Sign in failed because the database is unavailable.");
        }
    }
}
