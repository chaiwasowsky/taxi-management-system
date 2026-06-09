package taxi;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.UUID;

public class Trip {

    public static final double PRICE_PER_KM = 30.0;

    private String id;
    private Client client;
    private TripDetails details;
    private String dateTime;
    private double cost;

    public Trip(Client client, TripDetails details, String dateTime) {

        if (client == null) throw new IllegalArgumentException("Клієнт не може бути null");

        if (details == null) throw new IllegalArgumentException("Деталі поїздки не можуть бути null");

        if (dateTime == null || dateTime.trim().isEmpty())
            throw new IllegalArgumentException("Дата/час не можуть бути порожніми");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        try {
            LocalDateTime.parse(dateTime.trim(), fmt);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Дата/час повинні бути у форматі yyyy-MM-dd HH:mm");
        }

        this.id = UUID.randomUUID().toString();
        this.client = client;
        this.details = details;
        this.dateTime = dateTime.trim();
        this.cost = details.getDistanceKm() * PRICE_PER_KM;
    }

    public String getId() { return id; }
    public Client getClient() { return client; }
    public TripDetails getDetails() { return details; }
    public String getDateTime() { return dateTime; }
    public double getCost() { return cost; }

    public boolean isSameTrip(Trip other) {
        if (other == null) return false;

        if (!this.client.getId().equals(other.client.getId()))
            return false;

        if (!this.details.getPickupAddress().equalsIgnoreCase(other.details.getPickupAddress()))
            return false;

        if (!this.details.getDestinationAddress().equalsIgnoreCase(other.details.getDestinationAddress()))
            return false;

        if (Double.compare(this.details.getDistanceKm(), other.details.getDistanceKm()) != 0)
            return false;

        if (!this.dateTime.equals(other.dateTime))
            return false;

        if (!this.details.getNotes().equals(other.details.getNotes()))
            return false;

        return true;
    }

    @Override
    public String toString() {
        return client.getFullName() + ": " + details.toString() +
                ", " + String.format("%.2f грн", cost) +
                ", " + dateTime;
    }
}
