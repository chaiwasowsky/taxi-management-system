package taxi;

public class AuthService {

    private static final String LOGIN = "dispatcher_1";
    private static final String PASSWORD = "12345";

    private Dispatcher dispatcher = new Dispatcher(
            "Бояркіна Анастасія",
            "+380686931300"
    );

    public Dispatcher authenticate(String login, String password) {
        if (LOGIN.equals(login) && PASSWORD.equals(password)) {
            return dispatcher;
        }
        return null;
    }
}


