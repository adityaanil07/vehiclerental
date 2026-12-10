public class BookingThread extends Thread {
    private RentalService rentalService;
    private String customerId;
    private String vehicleId;
    private int rentalDays;

    public BookingThread(RentalService rentalService, String customerId,
                         String vehicleId, int rentalDays) {
        this.rentalService = rentalService;
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.rentalDays = rentalDays;
    }

    @Override
    public void run() {
        String result = rentalService.bookVehicle(
                customerId, vehicleId, rentalDays);
        System.out.println(Thread.currentThread().getName()
                + " -> " + result);
    }
}
