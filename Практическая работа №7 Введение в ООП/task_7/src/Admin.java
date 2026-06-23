import java.io.Serializable;

public class Admin extends Person implements Serializable {
    private static int adminCounter = 1000;
    private String adminPin;

    public Admin(String username, String password, String adminPin) {
        super("ADM-" + (++adminCounter), username, password);
        this.adminPin = adminPin;
    }

    @Override
    public String getRole() {
        return "Сотрудник";
    }

    @Override
    public String toString() {
        return String.format("%s | PIN: %s", super.toString(), adminPin);
    }

    public Admin(String id, String username, String password, String adminPin) {
        super(id, username, password);
        this.adminPin = adminPin;
        int num = Integer.parseInt(id.substring(4));
        if (num > adminCounter) {
            adminCounter = num;
        }
    }

    public String getAdminPin() {
        return adminPin;
    }
    public boolean checkPin(String pin)
    {
        return this.adminPin.equals(pin);
    }
}