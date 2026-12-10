import java.util.ArrayList;

public class RentalService {
    private ArrayList<Vehicle> vehicles;
    private ArrayList<Customer> customers;
    private ArrayList<Booking> bookings;
    private int nextBookingNumber = 1;

    public RentalService(ArrayList<Vehicle> vehicles,
                         ArrayList<Customer> customers) {
        this.vehicles = vehicles;
        this.customers = customers;
        this.bookings = new ArrayList<>();
    }

    public ArrayList<Vehicle> getVehicles() { return vehicles; }\n    public ArrayList<Customer> getCustomers() { return customers; }\n    public ArrayList<Booking> getBookings() { return bookings; }\n\n    // synchronized prevents two threads from booking the same vehicle together.
    public synchronized String bookVehicle(String customerId,
                                           String vehicleId,
                                           int rentalDays) {
        if (rentalDays <= 0) {
            return "Rental days must be greater than zero.";
        }

        Customer selectedCustomer = null;
        for (Customer customer : customers) {
            if (customer.getCustomerId().equalsIgnoreCase(customerId)) {
                selectedCustomer = customer;
                break;
            }
        }

        if (selectedCustomer == null) {
            return "Customer ID not found. Please register the customer first.";
        }

        Vehicle selectedVehicle = null;
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getVehicleId().equalsIgnoreCase(vehicleId)) {
                selectedVehicle = vehicle;
                break;
            }
        }

        if (selectedVehicle == null) {
            return "Vehicle ID not found.";
        }

        if (!selectedVehicle.isAvailable()) {
            return "Sorry, this vehicle is already rented.";
        }

        double totalAmount = selectedVehicle.getPricePerDay() * rentalDays;
        if (!Double.isFinite(totalAmount)) {
            return "The total rental amount is too large. Please enter fewer rental days.";
        }

        String bookingId = "BK" + nextBookingNumber++;

        Booking booking = new Booking(bookingId, selectedCustomer,
                selectedVehicle, rentalDays, totalAmount);

        bookings.add(booking);
        selectedVehicle.setAvailable(false);
        FileManager.saveRecord("bookings.txt", bookingId + " | Customer: "
                + selectedCustomer.getName() + " | Vehicle: "
                + selectedVehicle.getVehicleId() + " | Days: " + rentalDays
                + " | Amount: Rs." + totalAmount + " | Status: Active");

        return "Booking successful! Your booking ID is " + bookingId
                + ". Total amount: Rs." + totalAmount;
    }

    public synchronized String returnVehicle(String bookingId) {
        for (Booking booking : bookings) {
            if (booking.getBookingId().equalsIgnoreCase(bookingId)) {
                if (booking.isReturned()) {
                    return "This booking has already been returned.";
                }

                booking.setReturned(true);
                booking.getVehicle().setAvailable(true);
                FileManager.saveRecord("returns.txt", bookingId
                        + " | Vehicle: " + booking.getVehicle().getVehicleId()
                        + " | Returned successfully | Amount: Rs."
                        + booking.getTotalAmount());

                System.out.println("\n========== RETURN BILL ==========");
                booking.displayDetails();
                System.out.println("=================================");
                return "Vehicle returned successfully. The vehicle is now available.";
            }
        }
        return "Booking ID not found.";
    }

    public void viewBookings() {
        if (bookings.isEmpty()) {
            System.out.println("No bookings available.");
            return;
        }

        System.out.println("\n--- BOOKING HISTORY ---");
        for (Booking booking : bookings) {
            booking.displayDetails();
        }
    }
}
