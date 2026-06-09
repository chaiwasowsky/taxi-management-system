package taxi;

public class Dispatcher extends Person {

    public Dispatcher(String fullName, String phoneNumber) {
        super(fullName, phoneNumber);
    }

    @Override
    public String toString() {
        return "Диспетчер: " + getFullName();
    }
}
