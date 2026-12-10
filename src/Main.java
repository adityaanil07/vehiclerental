import java.util.ArrayList;
import javax.swing.SwingUtilities;

public class Main {
    private static final ArrayList<Vehicle> vehicles = new ArrayList<>();
    private static final ArrayList<Customer> customers = new ArrayList<>();

    public static void main(String[] args) {
        vehicles.add(new Car("C101", "Maruti", "Swift", 1800, 5));
        vehicles.add(new Car("C102", "Hyundai", "i20", 2200, 5));
        vehicles.add(new Bike("B101", "Honda", "Activa", 500, 110));
        vehicles.add(new Bike("B102", "Royal Enfield", "Classic 350", 900, 350));

        RentalService service = new RentalService(vehicles, customers);
        Admin admin = new Admin("admin", "admin123");
        SwingUtilities.invokeLater(() -> new SwingUI(vehicles, customers, service, admin).setVisible(true));
    }
}
