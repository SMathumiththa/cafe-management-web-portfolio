package cafe.management.web;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.streams.DownloadHandler;
import com.vaadin.flow.server.streams.DownloadResponse;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import model.CafeBill;
import dao.billDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Route("pos")
public class PosView extends VerticalLayout implements BeforeEnterObserver {
    private static final Logger LOGGER = LoggerFactory.getLogger(PosView.class);
    private static final List<Product> CATALOG = createCatalog();

    private final Map<Product, Integer> cart = new LinkedHashMap<>();
    private final TextField search = new TextField("Search menu");
    private final ComboBox<String> category = new ComboBox<>("Category");
    private final FlexLayout menuCards = new FlexLayout();
    private final Grid<CartRow> cartGrid = new Grid<>();
    private final Grid<CafeBill> billsGrid = new Grid<>();
    private final VerticalLayout orderPage = new VerticalLayout();
    private final VerticalLayout billsPage = new VerticalLayout();
    private final Span totalLabel = new Span();
    private final Span signedInLabel = new Span();
    private final Tab orderTab = new Tab("Menu & order");
    private final Tab billsTab = new Tab("Bills & receipts");
    private String email;

    public PosView() {
        addClassName("pos-page");
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        HorizontalLayout header = new HorizontalLayout();
        header.addClassName("pos-header");
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        H2 brand = new H2("Brew & Bean");
        brand.addClassName("pos-brand");
        brand.getStyle().set("margin", "0");
        Button signOut = new Button("Sign out", event -> {
            VaadinSession.getCurrent().setAttribute(String.class, null);
            UI.getCurrent().navigate(LoginView.class);
        });
        header.add(brand, signedInLabel, signOut);
        header.expand(signedInLabel);

        Tabs tabs = new Tabs(orderTab, billsTab);
        tabs.setWidthFull();
        tabs.addSelectedChangeListener(event -> showSelectedPage(tabs));
        configureOrderPage();
        configureBillsPage();
        billsPage.setVisible(false);
        add(header, tabs, orderPage, billsPage);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String currentEmail = VaadinSession.getCurrent().getAttribute(String.class);
        if (currentEmail == null || currentEmail.trim().isEmpty()) {
            event.forwardTo(LoginView.class);
            return;
        }
        email = currentEmail;
        signedInLabel.setText("Signed in as " + currentEmail);
        refreshBills();
    }

    private void configureOrderPage() {
        search.setPlaceholder("Try coffee, tea, snacks...");
        search.setClearButtonVisible(true);
        search.setWidthFull();
        category.setItems("All", "Coffee", "Tea", "Cold drinks", "Snacks", "Meals");
        category.setValue("All");
        category.setWidthFull();
        search.addValueChangeListener(event -> renderMenu());
        category.addValueChangeListener(event -> renderMenu());

        menuCards.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        menuCards.addClassName("menu-grid");
        Scroller menuScroller = new Scroller(menuCards);
        menuScroller.setSizeFull();
        menuScroller.setMinHeight("280px");
        menuScroller.setMaxHeight("66vh");

        VerticalLayout menuPanel = new VerticalLayout(new H3("Menu"), search, category, menuScroller);
        menuPanel.addClassName("menu-panel");
        menuPanel.setWidth("60%");
        menuPanel.setMinWidth("330px");
        menuPanel.setPadding(false);
        menuPanel.setSpacing(true);

        configureCart();
        VerticalLayout cartPanel = buildCartPanel();
        cartPanel.addClassName("cart-panel");
        cartPanel.setWidth("40%");
        cartPanel.setMinWidth("320px");
        cartPanel.setPadding(true);

        FlexLayout columns = new FlexLayout(menuPanel, cartPanel);
        columns.setWidthFull();
        columns.setFlexWrap(FlexLayout.FlexWrap.WRAP);
        orderPage.setPadding(false);
        orderPage.add(columns);
        renderMenu();
        updateCart();
    }

    private void configureCart() {
        cartGrid.addColumn(row -> row.product().name()).setHeader("Item").setFlexGrow(2);
        cartGrid.addColumn(row -> money(row.product().price())).setHeader("Price");
        cartGrid.addColumn(row -> row.quantity()).setHeader("Qty");
        cartGrid.addColumn(row -> money(row.product().price()
                .multiply(BigDecimal.valueOf(row.quantity())))).setHeader("Subtotal");
        cartGrid.setSelectionMode(Grid.SelectionMode.SINGLE);
        cartGrid.setWidthFull();
        cartGrid.setHeight("260px");
    }

    private VerticalLayout buildCartPanel() {
        H3 title = new H3("Current order");
        HorizontalLayout totalRow = new HorizontalLayout(new Span("Total"), totalLabel);
        totalRow.setWidthFull();
        totalRow.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        Button decrease = new Button("- Qty", event -> changeSelectedQuantity(-1));
        Button increase = new Button("+ Qty", event -> changeSelectedQuantity(1));
        Button remove = new Button("Remove item", event -> removeSelectedItem());
        Button clear = new Button("Clear order", event -> clearCart());
        FlexLayout itemActions = new FlexLayout(decrease, increase, remove, clear);
        itemActions.setWidthFull();
        itemActions.setFlexWrap(FlexLayout.FlexWrap.WRAP);

        Button checkout = new Button("Create bill", event -> createBill());
        checkout.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        checkout.setWidthFull();
        VerticalLayout panel = new VerticalLayout(title, cartGrid, itemActions, totalRow, checkout);
        panel.addClassName("cart-content");
        return panel;
    }

    private void configureBillsPage() {
        H3 title = new H3("Your recent bills");
        billsGrid.addColumn(bill -> bill.getId()).setHeader("Bill #");
        billsGrid.addColumn(bill -> bill.getCreatedAt().toLocalDateTime()
                .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")))
                .setHeader("Date & time");
        billsGrid.addColumn(bill -> money(bill.getTotal())).setHeader("Total");
        billsGrid.setWidthFull();
        billsGrid.setHeight("360px");
        billsGrid.setSelectionMode(Grid.SelectionMode.SINGLE);
        Button viewBill = new Button("View receipt", event -> viewSelectedBill());
        Button refresh = new Button("Refresh", event -> refreshBills());
        billsPage.setPadding(false);
        billsPage.addClassName("bills-page");
        billsPage.add(title, billsGrid, new HorizontalLayout(viewBill, refresh));
    }

    private void showSelectedPage(Tabs tabs) {
        boolean showOrder = tabs.getSelectedTab() == orderTab;
        orderPage.setVisible(showOrder);
        billsPage.setVisible(!showOrder);
        if (!showOrder) {
            refreshBills();
        }
    }

    private void renderMenu() {
        menuCards.removeAll();
        String term = search.getValue() == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        String selectedCategory = category.getValue();
        for (Product product : CATALOG) {
            boolean matchesText = product.name().toLowerCase(Locale.ROOT).contains(term)
                    || product.category().toLowerCase(Locale.ROOT).contains(term);
            boolean matchesCategory = selectedCategory == null || "All".equals(selectedCategory)
                    || selectedCategory.equals(product.category());
            if (!matchesText || !matchesCategory) {
                continue;
            }
            VerticalLayout content = new VerticalLayout();
            content.addClassName("menu-card-content");
            content.setPadding(true);
            content.setSpacing(true);
            HorizontalLayout top = new HorizontalLayout();
            top.setWidthFull();
            top.setAlignItems(FlexComponent.Alignment.CENTER);
            Span name = new Span(product.name());
            name.getStyle().set("font-weight", "bold");
            Span price = new Span(money(product.price()));
            top.add(name, price);
            top.expand(name);
            Button add = new Button("Add to order", event -> {
                cart.put(product, cart.getOrDefault(product, 0) + 1);
                updateCart();
            });
            add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            content.add(top, new Paragraph(product.category()), add);
            Div card = new Div(content);
            card.addClassName("menu-card");
            menuCards.add(card);
        }
        if (menuCards.getComponentCount() == 0) {
            menuCards.add(new Paragraph("No menu items match your search."));
        }
    }

    private void updateCart() {
        List<CartRow> rows = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
            rows.add(new CartRow(entry.getKey(), entry.getValue()));
            total = total.add(entry.getKey().price().multiply(BigDecimal.valueOf(entry.getValue())));
        }
        cartGrid.setItems(rows);
        totalLabel.setText(money(total));
    }

    private void changeSelectedQuantity(int change) {
        CartRow row = cartGrid.asSingleSelect().getValue();
        if (row == null) {
            Notification.show("Select an item in the order first.");
            return;
        }
        int quantity = cart.getOrDefault(row.product(), 0) + change;
        if (quantity <= 0) {
            cart.remove(row.product());
        } else {
            cart.put(row.product(), quantity);
        }
        updateCart();
    }

    private void removeSelectedItem() {
        CartRow row = cartGrid.asSingleSelect().getValue();
        if (row == null) {
            Notification.show("Select an item in the order first.");
            return;
        }
        cart.remove(row.product());
        updateCart();
    }

    private void clearCart() {
        cart.clear();
        updateCart();
    }

    private void createBill() {
        if (cart.isEmpty()) {
            Notification.show("Add at least one menu item before creating a bill.");
            return;
        }
        List<CafeBill.Line> lines = new ArrayList<>();
        for (Map.Entry<Product, Integer> entry : cart.entrySet()) {
            Product product = entry.getKey();
            lines.add(new CafeBill.Line(product.name(), product.category(), product.price(), entry.getValue()));
        }
        try {
            long billId = billDao.save(email, lines);
            cart.clear();
            updateCart();
            refreshBills();
            Notification.show("Bill #" + billId + " saved.");
            showReceipt(billId, lines, new Timestamp(System.currentTimeMillis()));
        } catch (SQLException ex) {
            LOGGER.error("Could not save cafe bill for account {}.", email, ex);
            Notification.show("The bill could not be saved. Check the database connection.");
        }
    }

    private void refreshBills() {
        if (email == null) {
            return;
        }
        try {
            billsGrid.setItems(billDao.getRecent(email));
        } catch (SQLException ex) {
            LOGGER.error("Could not load cafe bill history for account {}.", email, ex);
            Notification.show("Bill history could not be loaded from the database.");
        }
    }

    private void viewSelectedBill() {
        CafeBill bill = billsGrid.asSingleSelect().getValue();
        if (bill == null) {
            Notification.show("Select a bill to view its receipt.");
            return;
        }
        try {
            showReceipt(bill.getId(), billDao.getLines(bill.getId(), email), bill.getCreatedAt());
        } catch (SQLException ex) {
            LOGGER.error("Could not load cafe receipt #{} for account {}.", bill.getId(), email, ex);
            Notification.show("The selected receipt could not be loaded.");
        }
    }

    private void showReceipt(long billId, List<CafeBill.Line> lines, Timestamp createdAt) {
        Grid<CafeBill.Line> lineGrid = new Grid<>();
        lineGrid.addColumn(line -> line.getItemName()).setHeader("Item").setFlexGrow(2);
        lineGrid.addColumn(line -> line.getQuantity()).setHeader("Qty");
        lineGrid.addColumn(line -> money(line.getUnitPrice())).setHeader("Price");
        lineGrid.addColumn(line -> money(line.getLineTotal())).setHeader("Subtotal");
        lineGrid.setItems(lines);
        lineGrid.setWidthFull();
        lineGrid.setHeight("260px");

        BigDecimal total = BigDecimal.ZERO;
        StringBuilder receipt = new StringBuilder();
        receipt.append("Brew & Bean Cafe\nBill #").append(billId)
                .append("\n").append(createdAt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")))
                .append("\n\n");
        for (CafeBill.Line line : lines) {
            total = total.add(line.getLineTotal());
            receipt.append(line.getItemName()).append(" x").append(line.getQuantity())
                    .append(" @ ").append(money(line.getUnitPrice()))
                    .append(" = ").append(money(line.getLineTotal())).append('\n');
        }
        receipt.append("\nTotal: ").append(money(total));

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Receipt #" + billId);
        dialog.setWidth("650px");
        byte[] receiptBytes = receipt.toString().getBytes(StandardCharsets.UTF_8);
        String fileName = "cafe-bill-" + billId + ".txt";
        DownloadHandler downloadHandler = DownloadHandler.fromInputStream(event ->
                new DownloadResponse(new ByteArrayInputStream(receiptBytes), fileName,
                        "text/plain; charset=UTF-8", receiptBytes.length));
        Anchor download = new Anchor(downloadHandler, "Download receipt");
        download.setDownload(true);
        Button close = new Button("Close", event -> dialog.close());
        dialog.add(new VerticalLayout(
                new Paragraph("Created " + createdAt.toLocalDateTime()
                        .format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"))),
                lineGrid,
                new Paragraph("Total: " + money(total)),
                new HorizontalLayout(download, close)));
        dialog.open();
    }

    private static String money(BigDecimal amount) {
        return "Rs. " + NumberFormat.getNumberInstance(new Locale("en", "IN"))
                .format(amount.setScale(2, java.math.RoundingMode.HALF_UP));
    }

    private static List<Product> createCatalog() {
        List<Product> products = new ArrayList<>();
        products.add(new Product("Espresso", "Coffee", new BigDecimal("180.00")));
        products.add(new Product("Cappuccino", "Coffee", new BigDecimal("240.00")));
        products.add(new Product("Cafe Latte", "Coffee", new BigDecimal("260.00")));
        products.add(new Product("Mocha", "Coffee", new BigDecimal("280.00")));
        products.add(new Product("Masala Tea", "Tea", new BigDecimal("120.00")));
        products.add(new Product("Green Tea", "Tea", new BigDecimal("140.00")));
        products.add(new Product("Iced Coffee", "Cold drinks", new BigDecimal("250.00")));
        products.add(new Product("Lemonade", "Cold drinks", new BigDecimal("160.00")));
        products.add(new Product("Veg Sandwich", "Snacks", new BigDecimal("220.00")));
        products.add(new Product("French Fries", "Snacks", new BigDecimal("180.00")));
        products.add(new Product("Paneer Wrap", "Meals", new BigDecimal("320.00")));
        products.add(new Product("Pasta", "Meals", new BigDecimal("380.00")));
        return products;
    }

    private record Product(String name, String category, BigDecimal price) {
    }

    private record CartRow(Product product, int quantity) {
    }
}
