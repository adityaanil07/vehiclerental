import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SwingUI extends JFrame {
    private static final Color NAVY = new Color(24, 35, 58);
    private static final Color BLUE = new Color(45, 105, 190);
    private static final Color LIGHT = new Color(244, 247, 252);
    private static final Color TEXT = new Color(42, 52, 68);

    private final ArrayList<Vehicle> vehicles;
    private final ArrayList<Customer> customers;
    private final RentalService service;
    private final Admin admin;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private JLabel vehicleCount, availableCount, customerCount, bookingCount;

    private final DefaultTableModel vehicleModel = new DefaultTableModel(
            new String[]{"ID", "Type", "Brand", "Model", "Daily Price", "Status"}, 0);
    private final DefaultTableModel customerModel = new DefaultTableModel(
            new String[]{"Customer ID", "Name", "Phone"}, 0);
    private final DefaultTableModel bookingModel = new DefaultTableModel(
            new String[]{"Booking ID", "Customer", "Vehicle", "Days", "Amount", "Status"}, 0);

    public SwingUI(ArrayList<Vehicle> vehicles, ArrayList<Customer> customers,
                   RentalService service, Admin admin) {
        super("Vehicle Rental Management System");
        this.vehicles = vehicles;
        this.customers = customers;
        this.service = service;
        this.admin = admin;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(LIGHT);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainArea(), BorderLayout.CENTER);
        refreshAll();
        cardLayout.show(content, "Dashboard");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(205, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("<html><center>DRIVE<br>RENTALS</center></html>", SwingConstants.CENTER);
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 23));
        brand.setAlignmentX(CENTER_ALIGNMENT);
        brand.setBorder(BorderFactory.createEmptyBorder(28, 10, 35, 10));
        sidebar.add(brand);

        addNavButton(sidebar, "Dashboard", "Dashboard");
        addNavButton(sidebar, "Vehicles", "Vehicles");
        addNavButton(sidebar, "Customers", "Customers");
        addNavButton(sidebar, "Bookings", "Bookings");
        addNavButton(sidebar, "Admin Panel", "Admin");

        JLabel footer = new JLabel("  VEHICLE RENTAL SYSTEM");
        footer.setForeground(new Color(175, 190, 215));
        footer.setFont(new Font("SansSerif", Font.PLAIN, 10));
        footer.setBorder(BorderFactory.createEmptyBorder(25, 8, 15, 8));
        footer.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(footer);
        return sidebar;
    }

    private void addNavButton(JPanel sidebar, String label, String page) {
        JButton button = new JButton(label);
        button.setMaximumSize(new Dimension(190, 46));
        button.setAlignmentX(CENTER_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(NAVY);
        button.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 10));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.addActionListener(e -> {
            refreshAll();
            cardLayout.show(content, page);
        });
        sidebar.add(button);
    }

    private JPanel createMainArea() {
        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(LIGHT);
        main.setBorder(BorderFactory.createEmptyBorder(22, 25, 22, 25));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Vehicle Rental Management");
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setForeground(TEXT);
        JLabel subtitle = new JLabel("Manage vehicles, customers and bookings");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(110, 120, 135));
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 4));
        titles.setOpaque(false);
        titles.add(title);
        titles.add(subtitle);
        top.add(titles, BorderLayout.WEST);
        main.add(top, BorderLayout.NORTH);

        content.setOpaque(false);
        content.add(dashboardPanel(), "Dashboard");
        content.add(tablePage("Vehicle Inventory", new JTable(vehicleModel),
                "Refresh Vehicles", this::refreshVehicles, null), "Vehicles");
        content.add(customerPage(), "Customers");
        content.add(bookingPage(), "Bookings");
        content.add(adminPage(), "Admin");
        main.add(content, BorderLayout.CENTER);
        return main;
    }

    private JPanel dashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setOpaque(false);

        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setOpaque(false);
        vehicleCount = new JLabel("0");
        availableCount = new JLabel("0");
        customerCount = new JLabel("0");
        bookingCount = new JLabel("0");
        cards.add(statCard("TOTAL VEHICLES", vehicleCount, BLUE));
        cards.add(statCard("AVAILABLE", availableCount, new Color(35, 150, 105)));
        cards.add(statCard("CUSTOMERS", customerCount, new Color(125, 85, 180)));
        cards.add(statCard("TOTAL BOOKINGS", bookingCount, new Color(210, 135, 45)));

        JPanel lower = new JPanel(new BorderLayout(0, 12));
        lower.setBackground(Color.WHITE);
        lower.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        JLabel quickTitle = new JLabel("Quick Actions");
        quickTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        JPanel actions = new JPanel(new GridLayout(1, 3, 12, 0));
        actions.setOpaque(false);
        JButton register = actionButton("Register Customer");
        JButton book = actionButton("Book a Vehicle");
        JButton view = actionButton("View Vehicles");
        register.addActionListener(e -> { cardLayout.show(content, "Customers"); registerCustomer(); });
        book.addActionListener(e -> { cardLayout.show(content, "Bookings"); bookVehicle(); });
        view.addActionListener(e -> cardLayout.show(content, "Vehicles"));
        actions.add(register);
        actions.add(book);
        actions.add(view);
        lower.add(quickTitle, BorderLayout.NORTH);
        lower.add(actions, BorderLayout.CENTER);

        panel.add(cards, BorderLayout.NORTH);
        panel.add(lower, BorderLayout.CENTER);
        return panel;
    }

    private JPanel statCard(String label, JLabel value, Color accent) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
                BorderFactory.createEmptyBorder(18, 15, 18, 12)));
        JLabel heading = new JLabel(label);
        heading.setForeground(new Color(115, 125, 140));
        heading.setFont(new Font("SansSerif", Font.BOLD, 11));
        value.setForeground(TEXT);
        value.setFont(new Font("SansSerif", Font.BOLD, 27));
        card.add(heading);
        card.add(value);
        return card;
    }

    private JButton actionButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(BLUE);
        button.setBackground(new Color(239, 245, 255));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(16, 10, 16, 10));
        return button;
    }

    private JPanel tablePage(String heading, JTable table, String refreshText,
                             Runnable refresh, JButton extra) {
        styleTable(table);
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel title = new JLabel(heading);
        title.setFont(new Font("SansSerif", Font.BOLD, 19));
        title.setForeground(TEXT);
        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        JButton refreshButton = actionButton(refreshText);
        refreshButton.addActionListener(e -> refresh.run());
        buttons.add(refreshButton);
        if (extra != null) buttons.add(extra);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setGridColor(new Color(230, 234, 240));
        table.setSelectionBackground(new Color(220, 234, 252));
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(232, 239, 249));
        table.getTableHeader().setForeground(TEXT);
        table.setFillsViewportHeight(true);
    }

    private JPanel customerPage() {
        JButton register = actionButton("Register Customer");
        register.addActionListener(e -> registerCustomer());
        return tablePage("Customer Directory", new JTable(customerModel),
                "Refresh Customers", this::refreshCustomers, register);
    }

    private JPanel bookingPage() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel title = new JLabel("Rental Bookings");
        title.setFont(new Font("SansSerif", Font.BOLD, 19));
        title.setForeground(TEXT);
        JPanel actions = new JPanel(new GridLayout(1, 3, 12, 0));
        actions.setOpaque(false);
        JButton book = actionButton("Book a Vehicle");
        JButton ret = actionButton("Return a Vehicle");
        JButton refresh = actionButton("Refresh History");
        book.addActionListener(e -> bookVehicle());
        ret.addActionListener(e -> returnVehicle());
        refresh.addActionListener(e -> refreshBookings());
        actions.add(book);
        actions.add(ret);
        actions.add(refresh);
        JTable table = new JTable(bookingModel);
        styleTable(table);
        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel adminPage() {
        JPanel panel = new JPanel(new GridLayout(5, 1, 12, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(35, 90, 35, 90));
        JButton login = actionButton("Admin Login");
        JButton add = actionButton("Add Vehicle");
        JButton search = actionButton("Search Vehicle");
        JButton update = actionButton("Update Rental Price");
        JButton remove = actionButton("Remove Vehicle");
        login.addActionListener(e -> adminLogin());
        add.addActionListener(e -> withAdmin(this::addVehicle));
        search.addActionListener(e -> withAdmin(this::searchVehicle));
        update.addActionListener(e -> withAdmin(this::updatePrice));
        remove.addActionListener(e -> withAdmin(this::removeVehicle));
        panel.add(login);
        panel.add(add);
        panel.add(search);
        panel.add(update);
        panel.add(remove);
        return panel;
    }

    private boolean authenticateAdmin() {
        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();
        Object[] fields = {"Username:", user, "Password:", pass};
        if (JOptionPane.showConfirmDialog(this, fields, "Admin Login",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return false;
        return admin.login(user.getText().trim(), new String(pass.getPassword()));
    }

    private void adminLogin() {
        if (authenticateAdmin()) info("Admin login successful.");
        else error("Invalid admin credentials.");
    }

    private void withAdmin(Runnable action) {
        if (authenticateAdmin()) action.run();
        else error("Admin authentication failed.");
    }

    private void registerCustomer() {
        JTextField id = new JTextField(), name = new JTextField(), phone = new JTextField();
        Object[] fields = {"Customer ID:", id, "Name:", name, "Phone:", phone};
        if (JOptionPane.showConfirmDialog(this, fields, "Register Customer",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        String customerId = id.getText().trim(), customerName = name.getText().trim();
        String customerPhone = phone.getText().trim();
        if (customerId.isEmpty() || customerName.isEmpty() || customerPhone.isEmpty()) {
            error("All fields are required."); return;
        }
        for (Customer c : customers) {
            if (c.getCustomerId().equalsIgnoreCase(customerId)) {
                error("Customer ID already exists."); return;
            }
        }
        customers.add(new Customer(customerId, customerName, customerPhone));
        FileManager.saveRecord("customers.txt", customerId + " | " + customerName + " | " + customerPhone);
        refreshAll();
        info("Customer registered successfully.");
    }

    private void bookVehicle() {
        if (customers.isEmpty()) { error("Register a customer before booking."); return; }
        JTextField customerId = new JTextField(), vehicleId = new JTextField(), days = new JTextField();
        Object[] fields = {"Customer ID:", customerId, "Vehicle ID:", vehicleId, "Rental days:", days};
        if (JOptionPane.showConfirmDialog(this, fields, "New Booking",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String result = service.bookVehicle(customerId.getText().trim(),
                    vehicleId.getText().trim(), Integer.parseInt(days.getText().trim()));
            JOptionPane.showMessageDialog(this, result);
            refreshAll();
        } catch (NumberFormatException ex) { error("Rental days must be a whole number."); }
    }

    private void returnVehicle() {
        String id = JOptionPane.showInputDialog(this, "Enter booking ID:");
        if (id == null || id.trim().isEmpty()) return;
        String result = service.returnVehicle(id.trim());
        JOptionPane.showMessageDialog(this, result);
        refreshAll();
    }

    private void addVehicle() {
        String[] types = {"Car", "Bike"};
        String type = (String) JOptionPane.showInputDialog(this, "Vehicle type:",
                "Add Vehicle", JOptionPane.QUESTION_MESSAGE, null, types, types[0]);
        if (type == null) return;
        JTextField id = new JTextField(), brand = new JTextField(), model = new JTextField();
        JTextField price = new JTextField(), capacity = new JTextField();
        Object[] fields = {"Vehicle ID:", id, "Brand:", brand, "Model:", model,
                "Daily price:", price, type.equals("Car") ? "Seats:" : "Engine CC:", capacity};
        if (JOptionPane.showConfirmDialog(this, fields, "Add Vehicle",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String vehicleId = id.getText().trim(), b = brand.getText().trim(), m = model.getText().trim();
            double p = Double.parseDouble(price.getText().trim());
            int c = Integer.parseInt(capacity.getText().trim());
            if (vehicleId.isEmpty() || b.isEmpty() || m.isEmpty() || !Double.isFinite(p) || p <= 0 || c <= 0) {
                error("Enter valid vehicle details."); return;
            }
            if (findVehicle(vehicleId) != null) { error("Vehicle ID already exists."); return; }
            if (type.equals("Car")) vehicles.add(new Car(vehicleId, b, m, p, c));
            else vehicles.add(new Bike(vehicleId, b, m, p, c));
            FileManager.saveRecord("vehicles.txt", vehicleId + " | " + type + " | " + b + " | " + m + " | Rs." + p);
            refreshAll();
            info("Vehicle added successfully.");
        } catch (NumberFormatException ex) { error("Price and capacity must be valid numbers."); }
    }

    private Vehicle findVehicle(String id) {
        for (Vehicle v : vehicles) if (v.getVehicleId().equalsIgnoreCase(id)) return v;
        return null;
    }

    private void searchVehicle() {
        String id = JOptionPane.showInputDialog(this, "Enter vehicle ID:");
        if (id == null) return;
        Vehicle v = findVehicle(id.trim());
        if (v == null) { error("Vehicle not found."); return; }
        info(v.getVehicleId() + " | " + v.getVehicleType() + " | " + v.getBrand()
                + " " + v.getModel() + " | Rs." + v.getPricePerDay() + "/day | "
                + (v.isAvailable() ? "Available" : "Rented"));
    }

    private void updatePrice() {
        String id = JOptionPane.showInputDialog(this, "Enter vehicle ID:");
        if (id == null) return;
        Vehicle v = findVehicle(id.trim());
        if (v == null) { error("Vehicle not found."); return; }
        String input = JOptionPane.showInputDialog(this, "New daily price:", v.getPricePerDay());
        if (input == null) return;
        try {
            double p = Double.parseDouble(input.trim());
            if (!Double.isFinite(p) || p <= 0) { error("Enter a positive price."); return; }
            v.setPricePerDay(p);
            FileManager.saveRecord("vehicles.txt", id.trim() + " | Price updated to Rs." + p);
            refreshAll();
            info("Rental price updated.");
        } catch (NumberFormatException ex) { error("Enter a valid amount."); }
    }

    private void removeVehicle() {
        String id = JOptionPane.showInputDialog(this, "Enter vehicle ID:");
        if (id == null) return;
        Vehicle v = findVehicle(id.trim());
        if (v == null) { error("Vehicle not found."); return; }
        if (!v.isAvailable()) { error("Cannot remove a rented vehicle."); return; }
        if (JOptionPane.showConfirmDialog(this, "Remove " + v.getBrand() + " " + v.getModel() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            vehicles.remove(v);
            FileManager.saveRecord("vehicle-removals.txt", v.getVehicleId() + " | Removed");
            refreshAll();
            info("Vehicle removed successfully.");
        }
    }

    private void refreshAll() {
        refreshVehicles();
        refreshCustomers();
        refreshBookings();
        if (vehicleCount != null) {
            vehicleCount.setText(String.valueOf(vehicles.size()));
            int available = 0;
            for (Vehicle v : vehicles) if (v.isAvailable()) available++;
            availableCount.setText(String.valueOf(available));
            customerCount.setText(String.valueOf(customers.size()));
            bookingCount.setText(String.valueOf(service.getBookings().size()));
        }
    }

    private void refreshVehicles() {
        vehicleModel.setRowCount(0);
        for (Vehicle v : vehicles) vehicleModel.addRow(new Object[]{v.getVehicleId(),
                v.getVehicleType(), v.getBrand(), v.getModel(), v.getPricePerDay(),
                v.isAvailable() ? "Available" : "Rented"});
    }

    private void refreshCustomers() {
        customerModel.setRowCount(0);
        for (Customer c : customers) customerModel.addRow(new Object[]{
                c.getCustomerId(), c.getName(), c.getPhone()});
    }

    private void refreshBookings() {
        bookingModel.setRowCount(0);
        for (Booking b : service.getBookings()) bookingModel.addRow(new Object[]{
                b.getBookingId(), b.getCustomer().getName() + " (" + b.getCustomer().getCustomerId() + ")",
                b.getVehicle().getVehicleId(), b.getRentalDays(), b.getTotalAmount(),
                b.isReturned() ? "Returned" : "Active"});
    }

    private void info(String message) {
        JOptionPane.showMessageDialog(this, message, "Vehicle Rental", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Vehicle Rental", JOptionPane.ERROR_MESSAGE);
    }
}
