package taxi;

public class TripDetails {
    private String pickupAddress;
    private String destinationAddress;
    private double distanceKm;
    private String notes;

    public TripDetails(String pickupAddress, String destinationAddress, double distanceKm, String notes) {

        if (pickupAddress == null || pickupAddress.trim().isEmpty())
            throw new IllegalArgumentException("Адреса подачі не може бути порожня");

        if (destinationAddress == null || destinationAddress.trim().isEmpty())
            throw new IllegalArgumentException("Адреса прибуття не може бути порожня");

        if (distanceKm <= 0)
            throw new IllegalArgumentException("Відстань має бути додатнім числом");

        this.pickupAddress = pickupAddress.trim();
        this.destinationAddress = destinationAddress.trim();
        this.distanceKm = distanceKm;
        this.notes = (notes == null) ? "" : notes.trim();
    }

    public String getPickupAddress() { return pickupAddress; }
    public String getDestinationAddress() { return destinationAddress; }
    public double getDistanceKm() { return distanceKm; }
    public String getNotes() { return notes; }

    @Override
    public String toString() {
        return pickupAddress + " → " + destinationAddress +
                ", " + distanceKm + " км" +
                (!notes.isEmpty() ? " (" + notes + ")" : "");
    }
}
