package taxi;

import javax.swing.*;

public class TaxiMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            AuthService authService = new AuthService();
            ClientService clientService = new ClientService();
            TripService tripService = new TripService();
            DataStorage dataStorage = new DataStorage();

            dataStorage.loadFromCsv("taxi_data.csv", clientService, tripService);

            boolean loggedIn = false;
            int attempts = 0;

            Dispatcher dispatcher = null;

            while (!loggedIn && attempts < 3) {
                JTextField loginField = new JTextField();
                JPasswordField passField = new JPasswordField();

                Object[] message = {
                        "Логін:", loginField,
                        "Пароль:", passField
                };

                int result = JOptionPane.showConfirmDialog(
                        null,
                        message,
                        "Авторизація диспетчера",
                        JOptionPane.OK_CANCEL_OPTION);

                if (result != JOptionPane.OK_OPTION) {
                    System.exit(0);
                }

                String login = loginField.getText();
                String password = new String(passField.getPassword());

                dispatcher = authService.authenticate(login, password);

                if (dispatcher != null) {
                    loggedIn = true;
                }

                else {
                    attempts++;
                    JOptionPane.showMessageDialog(
                            null,
                            "Невірний логін або пароль. Спроба " + attempts + " з 3.");
                }
            }

            if (!loggedIn) {
                JOptionPane.showMessageDialog(null,
                        "Кількість спроб перевищено. Доступ заборонено.");
                System.exit(0);
            }

            MainWindow window = new MainWindow(dispatcher, clientService, tripService, dataStorage);
            window.setVisible(true);
        });
    }
}
