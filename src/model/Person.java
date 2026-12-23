package model;

// Абстрактний базовий клас для агента й клієнта: спільні id, ПІБ і телефон
public abstract class Person {
    // Без сетера, ідентифікатор не змінюється після створення
    private final String id;

    private String fullName;
    private String phoneNumber;

    protected Person(String id, String fullName, String phoneNumber) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Ідентифікатор не може бути порожнім");
        }
        this.id = id;
        setFullName(fullName);
        setPhoneNumber(phoneNumber);
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    // Сетери з перевіркою даних
    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("ПІБ не може бути порожнім");
        }

        String s = fullName.trim().replaceAll("\\s+", " ");
        String[] words = s.split(" ");
        if (words.length < 2 || words.length > 3) {
            throw new IllegalArgumentException("ПІБ має містити 2–3 слова (Прізвище Ім'я [По батькові])");
        }
        for (String w : words) {
            if (!Character.isUpperCase(w.charAt(0))) {
                throw new IllegalArgumentException("Кожне слово ПІБ має починатися з великої літери: " + w);
            }
            for (int i = 1; i < w.length(); i++) {
                char c = w.charAt(i);
                if (!Character.isLetter(c) && c != '\'' && c != '’' && c != 'ʼ' && c != '-') {
                    throw new IllegalArgumentException("Неприпустимий символ '" + c + "' у слові " + w);
                }
            }
        }
        this.fullName = s;
    }

    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.length() != 10) {
            throw new IllegalArgumentException("Номер телефону має містити 10 цифр");
        }
        for (int i = 0; i < phoneNumber.length(); i++) {
            if (!Character.isDigit(phoneNumber.charAt(i))) {
                throw new IllegalArgumentException("Номер телефону має містити лише цифри");
            }
        }
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return "[" + id + "]: " + fullName + ", тел. " + phoneNumber;
    }
}