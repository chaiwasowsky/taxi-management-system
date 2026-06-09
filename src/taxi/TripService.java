package taxi;

import java.util.*;
import java.util.stream.Collectors;

public class TripService {

    private List<Trip> trips = new ArrayList<>();

    public void addTrip(Trip t) {
        if (t == null) return;

        boolean exists = trips.stream().anyMatch(existing -> existing.isSameTrip(t));
        if (exists)
            throw new IllegalArgumentException("Така поїздка вже існує");

        trips.add(t);
        t.getClient().addTrip(t);
    }

    public void removeTrip(Trip t) {
        if (t != null) {
            trips.remove(t);
            t.getClient().removeTrip(t);
        }
    }

    public void removeTripsByClient(Client client) {
        if (client == null) return;

        trips.removeIf(t -> {
            boolean match = t.getClient().equals(client);
            if (match) client.removeTrip(t);
            return match;
        });
    }

    public List<Trip> getAllTrips() {
        return new ArrayList<>(trips);
    }

    public List<Trip> searchTrips(String client, String pickup, String dest,
                                  String dateTimePart, Double minDistance, Double maxDistance) {

        return trips.stream().filter(t -> {

            if (client != null && !client.isBlank() &&
                    !t.getClient().getFullName().toLowerCase().contains(client.toLowerCase()))
                return false;

            if (pickup != null && !pickup.isBlank() &&
                    !t.getDetails().getPickupAddress().toLowerCase().contains(pickup.toLowerCase()))
                return false;

            if (dest != null && !dest.isBlank() &&
                    !t.getDetails().getDestinationAddress().toLowerCase().contains(dest.toLowerCase()))
                return false;

            if (dateTimePart != null && !dateTimePart.isBlank() &&
                    !t.getDateTime().toLowerCase().contains(dateTimePart.toLowerCase()))
                return false;

            if (minDistance != null && t.getDetails().getDistanceKm() < minDistance)
                return false;

            if (maxDistance != null && t.getDetails().getDistanceKm() > maxDistance)
                return false;

            return true;
        }).collect(Collectors.toList());
    }

    public void clear() {
        trips.clear();
    }

    public Trip getMostExpensiveTrip() {
        return trips.stream()
                .max(Comparator.comparingDouble(Trip::getCost))
                .orElse(null);
    }

    public Trip getLongestTrip() {
        return trips.stream()
                .max(Comparator.comparingDouble(t -> t.getDetails().getDistanceKm()))
                .orElse(null);
    }

    public double getAverageDistanceKm() {
        return trips.stream()
                .mapToDouble(t -> t.getDetails().getDistanceKm())
                .average()
                .orElse(0.0);
    }

    public String getMostPopularDestination() {
        return trips.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getDetails().getDestinationAddress(),
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Немає даних");
    }
}
