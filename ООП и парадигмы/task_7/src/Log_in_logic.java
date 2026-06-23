
public class Log_in_logic {
    private Register_logic registerLogic;
    private Person currentUser;
    public Log_in_logic(Register_logic registerLogic) {
        this.registerLogic = registerLogic;
    }

    public boolean loginAsCustomer(String username, String password) {
        currentUser = registerLogic.loginCustomer(username, password);
        return currentUser != null;
    }

    public boolean loginAsAdmin(String username, String password, String pin) {
        currentUser = registerLogic.loginAdmin(username, password, pin);
        return currentUser != null;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean isCustomerLoggedIn() {
        return currentUser instanceof Customers;
    }

    public boolean isAdminLoggedIn() {
        return currentUser instanceof Admin;
    }

    public boolean isAnyoneLoggedIn() {
        return currentUser != null;
    }

    public Customers getCurrentCustomer() {
        if (currentUser instanceof Customers) {
            return (Customers) currentUser;
        }
        return null;
    }

    public Admin getCurrentAdmin() {
        if (currentUser instanceof Admin) {
            return (Admin) currentUser;
        }
        return null;
    }

    public void printCurrentUserInfo() {
        if (currentUser != null) {
            System.out.println(currentUser);
        }
    }
}