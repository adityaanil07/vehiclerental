import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SwingUI extends JFrame {
    private final ArrayList<Vehicle> vehicles;
    private final ArrayList<Customer> customers;
    private final RentalService service;
    private final Admin admin;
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
        setSize(1000, 650);
        setLocationRelativeTo(null);

        JLabel heading = new JLabel("VEHICLE RENTAL MANAGEMENT SYSTEM", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(23f));
        heading.setBorder(BorderFactory.createEmptyBorder(18, 5, 18, 5));
        add(heading, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Vehicles", tablePanel(new JTable(vehicleModel), "Refresh Vehicles", this::refreshVehicles));
        tabs.addTab("Customers", customerPanel());
        tabs.addTab("Bookings", bookingPanel());
        tabs.addTab("Admin", adminPanel());
        add(tabs, BorderLayout.CENTER);
        refreshAll();
    }

    private JPanel tablePanel(JTable table, String buttonText, Runnable action) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton button = new JButton(buttonText);
        button.addActionListener(e -> action.run());
        JPanel bottom = new JPanel();
        bottom.add(button);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel customerPanel() {
        JPanel panel = tablePanel(new JTable(customerModel), "Refresh Customers", this::refreshCustomers);
        JButton register = new JButton("Register Customer");
        register.addActionListener(e -> registerCustomer());
        JPanel buttons = new JPanel();
        buttons.add(register);
        buttons.add(new JButton("Refresh"));
        buttons.getComponent(1).addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { refreshCustomers(); }
        });
        panel.add(buttons, BorderLayout.NORTH);
        return panel;
    }

    private JPanel bookingPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 12, 12));
        JButton book = new JButton("Book a Vehicle");
        JButton ret = new JButton("Return a Vehicle");
        JButton history = new JButton("Refresh Booking History");
        book.addActionListener(e -> bookVehicle());
        ret.addActionListener(e -> returnVehicle());
        history.addActionListener(e -> refreshBookings());
        panel.add(book);
        panel.add(ret);
        panel.add(history);
        return panel;
    }

    private JPanel adminPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        JButton login = new JButton("Admin Login");
        JButton add = new JButton("Add Vehicle");
        JButton search = new JButton("Search Vehicle");
        JButton update = new JButton("Update Rental Price");
        JButton remove = new JButton("Remove Vehicle");
        login.addActionListener(e -> adminLogin());
        add.addActionListener(e -> withAdmin(this::addVehicle));
        search.addActionListener(e -> withAdmin(this::searchVehicle));
        update.addActionListener(e -> withAdmin(this::updatePrice));
        remove.addActionListener(e -> withAdmin(this::removeVehicle));
        panel.add(login); panel.add(add); panel.add(search); panel.add(update); panel.add(remove);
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
        refreshCustomers();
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
            JOptionPane.showMessageDialog(this, result, "Booking Result",
                    result.startsWith("Booking successful") ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            refreshAll();
        } catch (NumberFormatException ex) { error("Rental days must be a whole number."); }
    }

    private void returnVehicle() {
        String id = JOptionPane.showInputDialog(this, "Enter booking ID:");
        if (id == null || id.trim().isEmpty()) return;
        String result = service.returnVehicle(id.trim());
        JOptionPane.showMessageDialog(this, result, "Return Result");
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
            refreshVehicles();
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
            refreshVehicles();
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
            refreshVehicles();
            info("Vehicle removed successfully.");
        }
    }

    private void refreshAll() { refreshVehicles(); refreshCustomers(); refreshBookings(); }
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
