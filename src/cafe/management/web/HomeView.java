package cafe.management.web;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

@Route("")
public class HomeView extends VerticalLayout {

    public HomeView() {
        addClassName("landing-page");
        setWidthFull();
        setPadding(false);
        setSpacing(false);

        Div header = new Div();
        header.addClassName("site-header");
        Anchor brand = new Anchor("/", "BREW & BEAN");
        brand.addClassName("site-brand");
        Div navigation = new Div(
                new Anchor("#menu", "Our menu"),
                new Anchor("#about", "Our story"),
                new Anchor("login", "Sign in"),
                actionLink("Start an order", "login", true));
        navigation.addClassName("site-navigation");
        header.add(brand, navigation);

        Div hero = new Div();
        hero.addClassName("hero-section");
        Div copy = new Div();
        copy.addClassName("hero-copy");
        Span eyebrow = new Span("A GOOD CUP, A BETTER PAUSE");
        eyebrow.addClassName("eyebrow");
        H1 headline = new H1("Make room for a better coffee break.");
        Paragraph description = new Paragraph(
                "Thoughtful coffee, comforting bites, and a warm welcome—made fresh for the moments in between.");
        description.addClassName("hero-description");
        Div actions = new Div(
                actionLink("Explore the menu", "#menu", true),
                actionLink("Create an account", "register", false));
        actions.addClassName("hero-actions");
        copy.add(eyebrow, headline, description, actions);

        Div artwork = new Div();
        artwork.addClassName("hero-artwork");
        Div coffee = new Div();
        coffee.addClassName("coffee-illustration");
        coffee.add(new Span("B&B"));
        Div note = new Div();
        note.addClassName("artwork-note");
        note.add(new Span("YOUR EVERYDAY RITUAL"), new H3("Freshly made. Happily enjoyed."));
        artwork.add(coffee, note);
        hero.add(copy, artwork);

        Div ticker = new Div();
        ticker.addClassName("promise-strip");
        ticker.add(new Span("GOOD COFFEE, NO FUSS"),
                new Span("A MENU FOR EVERY MOOD"),
                new Span("YOUR ORDER, YOUR WAY"));

        Div menuSection = new Div();
        menuSection.addClassName("content-section");
        menuSection.setId("menu");
        Span menuEyebrow = new Span("FIND YOUR FAVOURITE");
        menuEyebrow.addClassName("eyebrow");
        H2 menuTitle = new H2("A little something for everyone.");
        Paragraph menuDescription = new Paragraph(
                "Ease into the day with a classic, cool down with something chilled, or make it a meal.");
        FlexLayout menuCards = new FlexLayout(
                featureCard("01", "Coffee", "From a bold espresso to a smooth, comforting latte."),
                featureCard("02", "Tea & coolers", "Slow-sipped tea and refreshing drinks for brighter afternoons."),
                featureCard("03", "Bites & meals", "Easy favourites to enjoy alongside your cup."));
        menuCards.addClassName("feature-grid");
        menuSection.add(menuEyebrow, menuTitle, menuDescription, menuCards);

        Div storySection = new Div();
        storySection.addClassName("story-section");
        storySection.setId("about");
        Div storyMark = new Div(new Span("TAKE A MOMENT"));
        storyMark.addClassName("story-mark");
        Div storyCopy = new Div();
        storyCopy.addClassName("story-copy");
        storyCopy.add(new Span("MORE THAN YOUR MORNING COFFEE"),
                new H2("A neighbourhood pause, served one cup at a time."),
                new Paragraph("Brew & Bean is here for the little moments: a first coffee, a catch-up with a friend, or a well-earned break. Pick what you love, place your order, and let us take care of the rest."),
                actionLink("Come on in", "login", true));
        storySection.add(storyMark, storyCopy);

        Div orderSection = new Div();
        orderSection.addClassName("order-cta");
        orderSection.add(new Span("YOUR NEXT FAVOURITE IS WAITING"),
                new H2("Shall we make you something good?"),
                new Paragraph("Sign in to browse the full menu, build your order, and keep track of your receipts."),
                actionLink("Start your order", "login", true));

        Div footer = new Div(
                new Anchor("/", "BREW & BEAN"),
                new Span("Made for good days and good coffee."),
                new Anchor("register", "Create an account"));
        footer.addClassName("site-footer");

        add(header, hero, ticker, menuSection, storySection, orderSection, footer);
    }

    private static Div featureCard(String number, String title, String description) {
        Div card = new Div();
        card.addClassName("feature-card");
        card.add(new Span(number), new H3(title), new Paragraph(description));
        return card;
    }

    private static Anchor actionLink(String label, String href, boolean primary) {
        Anchor link = new Anchor(href, label);
        link.addClassName(primary ? "action-link action-primary" : "action-link action-secondary");
        return link;
    }
}
