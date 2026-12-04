public class Car extends Vehicle {
    private int seatingCapacity;

    public Car(String vehicleId, String brand, String model,
               double pricePerDay, int seatingCapacity) {
        super(vehicleId, brand, model, pricePerDay);
        this.seatingCapacity = seatingCapacity;
    }

    public int getSeatingCapacity() { return seatingCapacity; }

    @Override
    public String getVehicleType() {
        return "Car (" + seatingCapacity + " seats)";
    }
}
