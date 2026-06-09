package taxi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainWindow extends JFrame {

    private Dispatcher dispatcher;

    private ClientService clientService;
    private TripService tripService;
    private DataStorage dataStorage;

    private JTable clientTable;
    private DefaultTableModel clientModel;

    private JTable tripTable;
    private DefaultTableModel tripModel;

    private List<Trip> fullTripList;

    public MainWindow(Dispatcher dispatcher, ClientService clientService, TripService tripService, DataStorage dataStorage) {
        this.dispatcher = dispatcher;
        this.clientService = clientService;
        this.tripService = tripService;
        this.dataStorage = dataStorage;

        setTitle("АСУ «Таксі» - Диспетчер: " + dispatcher.getFullName());
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setJMenuBar(createMenuBar());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Клієнти", createClientsPanel());
        tabs.addTab("Поїздки", createTripsPanel());
        tabs.addTab("Аналітика", createAnalyticsPanel());

        add(tabs, BorderLayout.CENTER);

        refreshClientsTable();
        refreshTripsTable();
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu fileMenu = new JMenu("Файл");

        JMenuItem saveItem = new JMenuItem("Зберегти дані...");
        saveItem.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = chooser.getSelectedFile().getAbsolutePath();
                if (!path.toLowerCase().endsWith(".csv"))
                    path += ".csv";
                dataStorage.saveToCsv(path, tripService.getAllTrips());
                JOptionPane.showMessageDialog(this, "Дані збережено:\n" + path);
            }
        });

        JMenuItem loadItem = new JMenuItem("Завантажити дані...");
        loadItem.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                String path = chooser.getSelectedFile().getAbsolutePath();
                boolean ok = dataStorage.loadFromCsv(path, clientService, tripService);
                if (ok) {
                    refreshClientsTable();
                    refreshTripsTable();
                    JOptionPane.showMessageDialog(this, "Дані успішно завантажено");
                } else {
                    JOptionPane.showMessageDialog(this, "Помилка завантаження");
                }
            }
        });

        JMenuItem exitItem = new JMenuItem("Вихід");
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        bar.add(fileMenu);

        return bar;
    }

    private JPanel createClientsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        clientModel = new DefaultTableModel(
                new Object[]{"ПІБ", "Телефон", "К-сть поїздок"}, 0
        );
        clientTable = new JTable(clientModel);
        clientTable.setAutoCreateRowSorter(true);

        panel.add(new JScrollPane(clientTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel();

        JButton addBtn = new JButton("Додати клієнта");
        JButton delBtn = new JButton("Видалити клієнта");

        addBtn.addActionListener(e -> showAddClientDialog());
        delBtn.addActionListener(e -> deleteSelectedClient());

        buttons.add(addBtn);
        buttons.add(delBtn);

        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }


    private JPanel createTripsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Пошук поїздок: "));

        JButton btnSearch = new JButton("Пошук");
        JButton btnReset = new JButton("Очистити фільтр");

        btnSearch.addActionListener(e -> showTripSearchDialog());
        btnReset.addActionListener(e -> {
            refreshTripsTable();
            JOptionPane.showMessageDialog(this, "Фільтр скинуто.");
        });

        searchPanel.add(btnSearch);
        searchPanel.add(btnReset);

        panel.add(searchPanel, BorderLayout.NORTH);

        tripModel = new DefaultTableModel(
                new Object[]{"Клієнт", "Звідки", "Куди", "Км", "Дата/час", "Сума", "Побажання"}, 0
        );
        tripTable = new JTable(tripModel);
        tripTable.setAutoCreateRowSorter(true);

        panel.add(new JScrollPane(tripTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel();

        JButton addBtn = new JButton("Створити поїздку");
        JButton delBtn = new JButton("Видалити поїздку");

        addBtn.addActionListener(e -> showAddTripDialog());
        delBtn.addActionListener(e -> deleteSelectedTrip());

        buttons.add(addBtn);
        buttons.add(delBtn);

        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createAnalyticsPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JButton b1 = new JButton("Найдорожча поїздка");
        JButton b2 = new JButton("Найдовша поїздка");
        JButton b3 = new JButton("Середня відстань");
        JButton b4 = new JButton("Популярний напрямок");

        b1.addActionListener(e -> showMessage(tripService.getMostExpensiveTrip()));
        b2.addActionListener(e -> showMessage(tripService.getLongestTrip()));
        b3.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Середня відстань: " +
                        String.format("%.2f км", tripService.getAverageDistanceKm())));
        b4.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Популярний пункт призначення: " +
                        tripService.getMostPopularDestination()));

        panel.add(b1);
        panel.add(b2);
        panel.add(b3);
        panel.add(b4);

        return panel;
    }

    private void showMessage(Trip t) {
        JOptionPane.showMessageDialog(this, t != null ? t.toString() : "Немає даних");
    }

    private void showAddClientDialog() {
        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();

        Object[] message = {
                "ПІБ клієнта:", nameField,
                "Телефон:", phoneField
        };

        if (JOptionPane.showConfirmDialog(this, message, "Новий клієнт",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

            try {
                Client c = new Client(nameField.getText(), phoneField.getText());
                clientService.addClient(c);
                refreshClientsTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void deleteSelectedClient() {
        int tableRow = clientTable.getSelectedRow();
        if (tableRow < 0) {
            JOptionPane.showMessageDialog(this, "Оберіть клієнта");
            return;
        }

        int row = clientTable.convertRowIndexToModel(tableRow);
        Client c = clientService.getAllClients().get(row);

        if (JOptionPane.showConfirmDialog(this,
                "Видалити клієнта разом з його поїздками?",
                "Підтвердження", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {

            tripService.removeTripsByClient(c);
            clientService.removeClient(c);

            refreshClientsTable();
            refreshTripsTable();
        }
    }

    private void showAddTripDialog() {
        List<Client> clients = clientService.getAllClients();
        if (clients.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Додайте хоча б одного клієнта");
            return;
        }

        JComboBox<Client> clientBox = new JComboBox<>(clients.toArray(new Client[0]));
        JTextField pickupField = new JTextField();
        JTextField destField = new JTextField();
        JTextField distanceField = new JTextField();
        JTextField dateTimeField = new JTextField("2025-12-03 18:30");
        JTextField notesField = new JTextField();

        Object[] message = {
                "Клієнт:", clientBox,
                "Адреса подачі:", pickupField,
                "Адреса прибуття:", destField,
                "Відстань (км):", distanceField,
                "Дата/час:", dateTimeField,
                "Побажання:", notesField
        };

        if (JOptionPane.showConfirmDialog(this, message, "Нова поїздка",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

            try {
                Client c = (Client) clientBox.getSelectedItem();
                double distance = Double.parseDouble(distanceField.getText().replace(",", "."));

                TripDetails details = new TripDetails(
                        pickupField.getText(),
                        destField.getText(),
                        distance,
                        notesField.getText()
                );

                Trip t = new Trip(c, details, dateTimeField.getText());
                tripService.addTrip(t);

                refreshTripsTable();
                refreshClientsTable();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Відстань має бути числом");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }

    private void deleteSelectedTrip() {
        int tableRow = tripTable.getSelectedRow();
        if (tableRow < 0) {
            JOptionPane.showMessageDialog(this, "Оберіть поїздку");
            return;
        }

        int row = tripTable.convertRowIndexToModel(tableRow);
        Trip t = tripService.getAllTrips().get(row);

        if (JOptionPane.showConfirmDialog(this,
                "Видалити поїздку?",
                "Підтвердження", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {

            tripService.removeTrip(t);
            refreshTripsTable();
            refreshClientsTable();
        }
    }

    private void showTripSearchDialog() {

        JTextField clientField = new JTextField();
        JTextField pickupField = new JTextField();
        JTextField destField = new JTextField();
        JTextField dateField = new JTextField();
        JTextField minDistField = new JTextField();
        JTextField maxDistField = new JTextField();

        Object[] message = {
                "ПІБ клієнта (частина):", clientField,
                "Адреса подачі (частина):", pickupField,
                "Адреса прибуття (частина):", destField,
                "Дата/час (частина):", dateField,
                "Мінімальна відстань:", minDistField,
                "Максимальна відстань:", maxDistField
        };

        if (JOptionPane.showConfirmDialog(this, message,
                "Пошук поїздок", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {

            Double minDist = null;
            Double maxDist = null;

            try {
                if (!minDistField.getText().isBlank())
                    minDist = Double.parseDouble(minDistField.getText());
                if (!maxDistField.getText().isBlank())
                    maxDist = Double.parseDouble(maxDistField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Відстань має бути числовою");
                return;
            }

            List<Trip> result = tripService.searchTrips(
                    clientField.getText(),
                    pickupField.getText(),
                    destField.getText(),
                    dateField.getText(),
                    minDist, maxDist
            );

            updateTripTable(result);

            JOptionPane.showMessageDialog(this,
                    "Знайдено поїздок: " + result.size());
        }
    }

    private void refreshClientsTable() {
        clientModel.setRowCount(0);
        for (Client c : clientService.getAllClients()) {
            clientModel.addRow(new Object[]{
                    c.getFullName(),
                    c.getPhoneNumber(),
                    c.getTrips().size()
            });
        }
    }

    private void refreshTripsTable() {
        fullTripList = tripService.getAllTrips();
        updateTripTable(fullTripList);
    }

    private void updateTripTable(List<Trip> list) {
        tripModel.setRowCount(0);

        for (Trip t : list) {
            tripModel.addRow(new Object[]{
                    t.getClient().getFullName(),
                    t.getDetails().getPickupAddress(),
                    t.getDetails().getDestinationAddress(),
                    t.getDetails().getDistanceKm(),
                    t.getDateTime(),
                    String.format("%.2f", t.getCost()),
                    t.getDetails().getNotes()
            });
        }
    }
}
