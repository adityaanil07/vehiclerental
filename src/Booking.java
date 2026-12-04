public class Booking {
    private String bookingId;
    private Customer customer;
    private Vehicle vehicle;
    private int rentalDays;
    private double totalAmount;

    public Booking(String bookingId, Customer customer, Vehicle vehicle,
                   int rentalDays, double totalAmount) {
        this.bookingId = bookingId;
        this.customer = customer;
        this.vehicle = vehicle;
        this.rentalDays = rentalDays;
        this.totalAmount = totalAmount;
    }

    public String getBookingId() { return bookingId; }
    public Customer getCustomer() { return customer; }
    public Vehicle getVehicle() { return vehicle; }
    public int getRentalDays() { return rentalDays; }
    public double getTotalAmount() { return totalAmount; }

    public void displayDetails() {
        System.out.println("\nBooking ID: " + bookingId);
        System.out.println("Customer: " + customer.getName()
                + " (" + customer.getCustomerId() + ")");
        System.out.println("Vehicle: " + vehicle.getBrand()
                + " " + vehicle.getModel()
                + " (" + vehicle.getVehicleId() + ")");
        System.out.println("Rental days: " + rentalDays);
        System.out.println("Total amount: Rs." + totalAmount);
    }
}
