package taxi;

import java.util.UUID;

public abstract class Person {
    private String id;
    private String fullName;
    private String phoneNumber;

    public Person(String fullName, String phoneNumber) {
        this.id = UUID.randomUUID().toString();
        setFullName(fullName);
        setPhoneNumber(phoneNumber);
    }

    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public String getPhoneNumber() { return phoneNumber; }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty())
            throw new IllegalArgumentException("ПІБ не може бути порожнім");

        if (!fullName.matches("[A-Za-zА-Яа-яІіЇїЄєҐґ'\\- ]+"))
            throw new IllegalArgumentException("ПІБ має містити лише літери");

        this.fullName = fullName.trim();
    }

    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty())
            throw new IllegalArgumentException("Телефон не може бути порожнім");

        String raw = phoneNumber.trim();

        String normalized = raw.replaceAll("[^0-9+]", "");

        if (normalized.startsWith("+")) {
            String digits = normalized.substring(1).replaceAll("[^0-9]", "");
            normalized = "+" + digits;
        } else {
            normalized = normalized.replaceAll("[^0-9]", "");
        }

        if (!normalized.matches("\\+?[0-9]{7,15}"))
            throw new IllegalArgumentException("Телефон має містити лише цифри (7–15)");

        this.phoneNumber = normalized;
    }

    @Override
    public String toString() {
        return fullName + " (" + phoneNumber + ")";
    }
}
