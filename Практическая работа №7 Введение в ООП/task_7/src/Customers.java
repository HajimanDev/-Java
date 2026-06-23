import java.io.Serializable;

public class Customers extends Person implements Serializable {
    private static int customerCounter = 1000;
    private float money;

    public Customers(String username, String password, float money) {
        super("CUS-" + (++customerCounter), username, password);
        this.money = money;
    }

    @Override
    public String getRole() {
        return "Покупатель";
    }

    @Override
    public String toString() {
        return String.format("%s | Баланс: %.2f руб", super.toString(), money);
    }

    public float getMoney() {

        return money;
    }
    public void setMoney(float money) {
        this.money = money;
    }

    public boolean spendMoney(float amount) {
        if (money >= amount) {
            money -= amount;
            return true;
        }
        return false;
    }

    public Customers(String id, String username, String password, float money) {
        super(id, username, password);
        this.money = money;
        int num = Integer.parseInt(id.substring(4));
        if (num > customerCounter) {
            customerCounter = num;
        }
    }
}
