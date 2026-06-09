package taxi;

import java.io.*;
import java.util.List;
import java.util.Locale;

public class DataStorage {

    public void saveToCsv(String filename, List<Trip> trips) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {

            for (Trip t : trips) {
                String notes = t.getDetails().getNotes();
                notes = notes.replace(";", ",");

                String line = String.format(Locale.US,
                        "%s;%s;%s;%s;%.2f;%s;%.2f;%s",
                        t.getClient().getFullName(),
                        t.getClient().getPhoneNumber(),
                        t.getDetails().getPickupAddress(),
                        t.getDetails().getDestinationAddress(),
                        t.getDetails().getDistanceKm(),
                        t.getDateTime(),
                        t.getCost(),
                        notes
                );

                bw.write(line);
                bw.newLine();
            }

        } catch (IOException e) {
            System.err.println("Помилка запису CSV: " + e.getMessage());
        }
    }

    public boolean loadFromCsv(String filename, ClientService clientService, TripService tripService) {

        File file = new File(filename);
        if (!file.exists()) return false;

        clientService.clear();
        tripService.clear();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;
            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) continue;

                String[] data = line.split(";");
                if (data.length < 7) continue;

                String name = data[0].trim();
                String phone = data[1].trim();
                String pickup = data[2].trim();
                String destination = data[3].trim();
                String distanceStr = data[4].trim().replace(",", ".");
                String dateTime = data[5].trim();
                String notes = (data.length >= 8) ? data[7].trim() : "";

                double distance;
                try {
                    distance = Double.parseDouble(distanceStr);
                } catch (NumberFormatException nfe) {
                    System.err.println("Пропущено рядок (некоректна відстань): " + line);
                    continue;
                }

                Client client = clientService.findByFullNameAndPhone(name, phone);
                if (client == null) {
                    client = new Client(name, phone);
                    clientService.addClient(client);
                }

                try {
                    TripDetails details = new TripDetails(pickup, destination, distance, notes);
                    Trip trip = new Trip(client, details, dateTime);
                    tripService.addTrip(trip);
                } catch (Exception ex) {
                    System.err.println("Пропущено рядок: " + ex.getMessage());
                }
            }

            return true;

        } catch (Exception e) {
            System.err.println("Помилка читання CSV: " + e.getMessage());
            return false;
        }
    }
}
