import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static final ArrayList<Vehicle> vehicles = new ArrayList<>();
    private static final ArrayList<Customer> customers = new ArrayList<>();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        addSampleVehicles();

        RentalService rentalService = new RentalService(vehicles, customers);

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

        System.out.println("\\nStarting two booking threads...");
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
