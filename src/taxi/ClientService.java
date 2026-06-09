package taxi;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ClientService {

    private List<Client> clients = new ArrayList<>();

    public void addClient(Client c) {
        if (c == null) return;

        boolean exists = clients.stream()
                .anyMatch(existing ->
                        existing.getFullName().equalsIgnoreCase(c.getFullName())
                                && existing.getPhoneNumber().equals(c.getPhoneNumber())
                );

        if (exists)
            throw new IllegalArgumentException("Такий клієнт вже існує");

        clients.add(c);
    }

    public void removeClient(Client c) {
        clients.remove(c);
    }

    public List<Client> getAllClients() {
        return new ArrayList<>(clients);
    }

    public void clear() {
        clients.clear();
    }

    public Client findByFullName(String fullName) {
        if (fullName == null) return null;
        String target = fullName.trim().toLowerCase();

        return clients.stream()
                .filter(c -> c.getFullName().toLowerCase().equals(target))
                .findFirst()
                .orElse(null);
    }

    public Client findByFullNameAndPhone(String fullName, String phone) {
        if (fullName == null || phone == null) return null;

        return clients.stream()
                .filter(c ->
                        c.getFullName().equalsIgnoreCase(fullName)
                                && c.getPhoneNumber().equals(phone)
                )
                .findFirst()
                .orElse(null);
    }

    public List<Client> search(String query) {
        if (query == null || query.trim().isEmpty())
            return getAllClients();

        String q = query.toLowerCase();

        return clients.stream()
                .filter(c ->
                        c.getFullName().toLowerCase().contains(q)
                                || c.getPhoneNumber().toLowerCase().contains(q)
                )
                .collect(Collectors.toList());
    }
}
