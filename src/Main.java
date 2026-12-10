import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static final ArrayList<Vehicle> vehicles = new ArrayList<>();
    private static final ArrayList<Customer> customers = new ArrayList<>();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        addSampleVehicles();

        RentalService rentalService = new RentalService(vehicles, customers);
        Admin admin = new Admin("admin", "admin123");

        int choice;
        do {
            System.out.println("\n===== VEHICLE RENTAL MANAGEMENT SYSTEM =====");
            System.out.println("1. View vehicles");
            System.out.println("2. Register customer");
            System.out.println("3. View customers");
            System.out.println("4. Book a vehicle");
            System.out.println("5. View booking history");
            System.out.println("6. Return a vehicle");
            System.out.println("7. View saved records");
            System.out.println("8. Test simultaneous booking");
            System.out.println("9. Admin login");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            while (!sc.hasNextInt()) {
                System.out.print("Please enter a number: ");
                sc.next();
            }
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    viewVehicles();
                    break;
                case 2:
                    registerCustomer(sc);
                    break;
                case 3:
                    viewCustomers();
                    break;
                case 4:
                    bookVehicle(sc, rentalService);
                    break;
                case 5:
                    rentalService.viewBookings();
                    break;
                case 6:
                    returnVehicle(sc, rentalService);
                    break;
                case 7:
                    viewSavedRecords();
                    break;
                case 8:
                    testSimultaneousBooking(sc, rentalService);
                    break;
                case 9:
                    adminLogin(sc, admin);
                    break;
                case 0:
                    System.out.println("Thank you for using the system!");
                    break;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        } while (choice != 0);

        sc.close();
    }

    private static void addSampleVehicles() {
        vehicles.add(new Car("C101", "Maruti", "Swift", 1800, 5));
        vehicles.add(new Car("C102", "Hyundai", "i20", 2200, 5));
        vehicles.add(new Bike("B101", "Honda", "Activa", 500, 110));
        vehicles.add(new Bike("B102", "Royal Enfield", "Classic 350", 900, 350));
    }

    private static void viewVehicles() {
        System.out.println("\n--- VEHICLE LIST ---");
        if (vehicles.isEmpty()) {
            System.out.println("No vehicles are currently registered.");
            return;
        }
        for (Vehicle vehicle : vehicles) {
            vehicle.displayDetails();
        }
    }

    private static void registerCustomer(Scanner sc) {
        System.out.print("Enter customer ID: ");
        String id = sc.nextLine().trim();

        for (Customer customer : customers) {
            if (customer.getCustomerId().equalsIgnoreCase(id)) {
                System.out.println("Customer ID already exists.");
                return;
            }
        }

        System.out.print("Enter customer name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter phone number: ");
        String phone = sc.nextLine().trim();

        if (id.isEmpty() || name.isEmpty() || phone.isEmpty()) {
            System.out.println("All fields are required.");
            return;
        }

        customers.add(new Customer(id, name, phone));
        FileManager.saveRecord("customers.txt", id + " | " + name + " | " + phone);
        System.out.println("Customer registered successfully!");
    }

    private static void viewCustomers() {
        System.out.println("\n--- CUSTOMER LIST ---");
        if (customers.isEmpty()) {
            System.out.println("No customers registered yet.");
            return;
        }
        for (Customer customer : customers) {
            customer.displayDetails();
        }
    }

    private static void testSimultaneousBooking(Scanner sc, RentalService rentalService) {
        if (customers.size() < 2) {
            System.out.println("Please register at least two customers first.");
            return;
        }

        viewCustomers();
        System.out.print("Enter first customer ID: ");
        String firstCustomer = sc.nextLine().trim();
        System.out.print("Enter second customer ID: ");
        String secondCustomer = sc.nextLine().trim();

        if (firstCustomer.equalsIgnoreCase(secondCustomer)) {
            System.out.println("Please enter two different customer IDs.");
            return;
        }

        viewVehicles();
        System.out.print("Enter the same vehicle ID for both customers: ");
        String vehicleId = sc.nextLine().trim();
        System.out.print("Enter rental days: ");

        if (!sc.hasNextInt()) {
            System.out.println("Please enter a valid number of days.");
            sc.nextLine();
            return;
        }
        int days = sc.nextInt();
        sc.nextLine();

        System.out.println("\nStarting two booking threads...");
        BookingThread thread1 = new BookingThread(
                rentalService, firstCustomer, vehicleId, days);
        BookingThread thread2 = new BookingThread(
                rentalService, secondCustomer, vehicleId, days);

        thread1.setName("Customer 1");
        thread2.setName("Customer 2");

        thread1.start();
        thread2.start();

        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Booking test was interrupted.");
        }

        System.out.println("Simultaneous booking test completed.");
    }

    private static void adminLogin(Scanner sc, Admin admin) {
        System.out.println("\n--- ADMIN LOGIN ---");
        System.out.print("Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine().trim();

        if (admin.login(username, password)) {
            System.out.println("Admin login successful!");
            adminMenu(sc);
        } else {
            System.out.println("Invalid username or password.");
        }
    }

    private static void adminMenu(Scanner sc) {
        int choice;
        do {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. Add vehicle");
            System.out.println("2. Search vehicle");
            System.out.println("3. Update rental price");
            System.out.println("4. Remove vehicle");
            System.out.println("5. View all vehicles");
            System.out.println("0. Logout");
            System.out.print("Enter your choice: ");

            while (!sc.hasNextInt()) {
                System.out.print("Please enter a number: ");
                sc.next();
            }
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    addVehicle(sc);
                    break;
                case 2:
                    searchVehicle(sc);
                    break;
                case 3:
                    updateVehiclePrice(sc);
                    break;
                case 4:
                    removeVehicle(sc);
                    break;
                case 5:
                    viewVehicles();
                    break;
                case 0:
                    System.out.println("Admin logged out.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 0);
    }

    private static void addVehicle(Scanner sc) {
        System.out.print("Enter vehicle type (car/bike): ");
        String type = sc.nextLine().trim().toLowerCase();

        System.out.print("Enter vehicle ID: ");
        String id = sc.nextLine().trim();

        for (Vehicle vehicle : vehicles) {
            if (vehicle.getVehicleId().equalsIgnoreCase(id)) {
                System.out.println("Vehicle ID already exists.");
                return;
            }
        }

        System.out.print("Enter brand: ");
        String brand = sc.nextLine().trim();
        System.out.print("Enter model: ");
        String model = sc.nextLine().trim();
        System.out.print("Enter rent per day: ");

        if (!sc.hasNextDouble()) {
            System.out.println("Please enter a valid amount.");
            sc.nextLine();
            return;
        }
        double price = sc.nextDouble();
        sc.nextLine();

        if (id.isEmpty() || brand.isEmpty() || model.isEmpty()
                || !Double.isFinite(price) || price <= 0) {
            System.out.println("Enter valid vehicle details.");
            return;
        }

        if (type.equals("car")) {
            System.out.print("Enter seating capacity: ");
            if (!sc.hasNextInt()) {
                System.out.println("Invalid seating capacity.");
                sc.nextLine();
                return;
            }
            int seats = sc.nextInt();
            sc.nextLine();
            if (seats <= 0) {
                System.out.println("Seating capacity must be positive.");
                return;
            }
            vehicles.add(new Car(id, brand, model, price, seats));
        } else if (type.equals("bike")) {
            System.out.print("Enter engine capacity (cc): ");
            if (!sc.hasNextInt()) {
                System.out.println("Invalid engine capacity.");
                sc.nextLine();
                return;
            }
            int cc = sc.nextInt();
            sc.nextLine();
            if (cc <= 0) {
                System.out.println("Engine capacity must be positive.");
                return;
            }
            vehicles.add(new Bike(id, brand, model, price, cc));
        } else {
            System.out.println("Vehicle type must be car or bike.");
            return;
        }

        FileManager.saveRecord("vehicles.txt", id + " | " + type + " | "
                + brand + " | " + model + " | Rs." + price);
        System.out.println("Vehicle added successfully!");
    }

    private static void searchVehicle(Scanner sc) {
        System.out.print("Enter vehicle ID to search: ");
        String id = sc.nextLine().trim();

        for (Vehicle vehicle : vehicles) {
            if (vehicle.getVehicleId().equalsIgnoreCase(id)) {
                System.out.println("--- VEHICLE FOUND ---");
                vehicle.displayDetails();
                return;
            }
        }
        System.out.println("Vehicle not found.");
    }

    private static void updateVehiclePrice(Scanner sc) {
        System.out.print("Enter vehicle ID: ");
        String id = sc.nextLine().trim();

        for (Vehicle vehicle : vehicles) {
            if (vehicle.getVehicleId().equalsIgnoreCase(id)) {
                System.out.println("Current rent per day: Rs." + vehicle.getPricePerDay());
                System.out.print("Enter new rent per day: ");

                if (!sc.hasNextDouble()) {
                    System.out.println("Please enter a valid amount.");
                    sc.nextLine();
                    return;
                }
                double newPrice = sc.nextDouble();
                sc.nextLine();

                if (!Double.isFinite(newPrice) || newPrice <= 0) {
                    System.out.println("Rent must be a positive finite amount.");
                    return;
                }

                vehicle.setPricePerDay(newPrice);
                FileManager.saveRecord("vehicles.txt", id
                        + " | Rental price updated to Rs." + newPrice);
                System.out.println("Rental price updated successfully!");
                return;
            }
        }
        System.out.println("Vehicle not found.");
    }

    private static void removeVehicle(Scanner sc) {
        System.out.print("Enter vehicle ID to remove: ");
        String id = sc.nextLine().trim();

        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle vehicle = vehicles.get(i);
            if (vehicle.getVehicleId().equalsIgnoreCase(id)) {
                if (!vehicle.isAvailable()) {
                    System.out.println("Cannot remove a vehicle that is currently rented.");
                    return;
                }
                vehicles.remove(i);
                FileManager.saveRecord("vehicle-removals.txt",
                        id + " | " + vehicle.getBrand() + " "
                        + vehicle.getModel() + " | Removed");
                System.out.println("Vehicle removed successfully!");
                return;
            }
        }
        System.out.println("Vehicle not found.");
    }

    private static void viewSavedRecords() {
        System.out.println("\n--- SAVED CUSTOMERS ---");
        FileManager.displayFile("customers.txt");

        System.out.println("\n--- SAVED BOOKINGS ---");
        FileManager.displayFile("bookings.txt");

        System.out.println("\n--- RETURN RECORDS ---");
        FileManager.displayFile("returns.txt");
    }

    private static void returnVehicle(Scanner sc, RentalService rentalService) {
        System.out.print("Enter booking ID: ");
        String bookingId = sc.nextLine().trim();
        System.out.println(rentalService.returnVehicle(bookingId));
    }

    private static void bookVehicle(Scanner sc, RentalService rentalService) {
        System.out.println("\n--- NEW VEHICLE BOOKING ---");
        if (customers.isEmpty()) {
            System.out.println("Please register a customer before booking.");
            return;
        }

        viewVehicles();
        System.out.print("\nEnter customer ID: ");
        String customerId = sc.nextLine().trim();
        System.out.print("Enter vehicle ID: ");
        String vehicleId = sc.nextLine().trim();
        System.out.print("Enter number of rental days: ");

        if (!sc.hasNextInt()) {
            System.out.println("Please enter a valid number of days.");
            sc.nextLine();
            return;
        }
        int days = sc.nextInt();
        sc.nextLine();

        System.out.println(rentalService.bookVehicle(customerId, vehicleId, days));
    }
}
