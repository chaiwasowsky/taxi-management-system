package taxi;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Client extends Person {

    private List<Trip> trips = new ArrayList<>();

    public Client(String fullName, String phoneNumber) {
        super(fullName, phoneNumber);
    }

    public void addTrip(Trip trip) {
        if (trip != null && !trips.contains(trip)) {
            trips.add(trip);
        }
    }

    public void removeTrip(Trip trip) {
        trips.remove(trip);
    }

    public List<Trip> getTrips() {
        return new ArrayList<>(trips);
    }

    @Override
    public String toString() {
        return "Клієнт: " + getFullName();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Client)) return false;
        Client client = (Client) o;
        return getFullName().equalsIgnoreCase(client.getFullName()) &&
                getPhoneNumber().equals(client.getPhoneNumber());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getFullName().toLowerCase(), getPhoneNumber());
    }
}
