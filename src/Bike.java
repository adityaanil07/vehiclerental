public class Bike extends Vehicle {
    private int engineCapacity;

    public Bike(String vehicleId, String brand, String model,
                double pricePerDay, int engineCapacity) {
        super(vehicleId, brand, model, pricePerDay);
        this.engineCapacity = engineCapacity;
    }

    public int getEngineCapacity() { return engineCapacity; }

    @Override
    public String getVehicleType() {
        return "Bike (" + engineCapacity + "cc)";
    }
}
