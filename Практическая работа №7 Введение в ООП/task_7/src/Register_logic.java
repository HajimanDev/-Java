import java.util.*;
import java.io.*;

public class Register_logic {
    private List<Customers> customers = new ArrayList<>();
    private List<Admin> admins = new ArrayList<>();
    private static final String CUSTOMERS_FILE = "C:\\Users\\world\\OneDrive\\Рабочий стол\\инфа\\ОАИП Основы алгоритмизации и программирования\\java\\Практическая работа №7 Введение в ООП\\task_7\\data\\customers.bin";
    private static final String ADMINS_FILE = "C:\\Users\\world\\OneDrive\\Рабочий стол\\инфа\\ОАИП Основы алгоритмизации и программирования\\java\\Практическая работа №7 Введение в ООП\\task_7\\data\\admins.bin";


    public Register_logic() {
        loadData();
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(CUSTOMERS_FILE))) {
            customers = (List<Customers>) ois.readObject();
        } catch (FileNotFoundException e) {
            customers = new ArrayList<>();
            customers.add(new Customers("user", "123", 1000f));
            saveData();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка загрузки покупателей: " + e.getMessage());
            customers = new ArrayList<>();
            customers.add(new Customers("user", "123", 1000f));
            saveData();
        }

        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ADMINS_FILE))){
            admins = (List<Admin>) ois.readObject();
        } catch (FileNotFoundException e){
            admins = new ArrayList<>();
            admins.add(new Admin("admin", "admin123", "1234"));
            saveData();
        }
        catch (IOException | ClassNotFoundException e){
            System.out.println("Ошибка загрузки покупателей: " + e.getMessage());
            admins = new ArrayList<>();
            admins.add(new Admin("admin", "admin123", "1234"));
            saveData();


        }

    }

    public void saveData() {
        try(ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(CUSTOMERS_FILE))) {
            oos.writeObject(customers);
        } catch (FileNotFoundException e) {
            System.out.println("Ошибка сохранения покупателей: " + e.getMessage());
            throw new RuntimeException(e);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения покупателей: " + e.getMessage());
            throw new RuntimeException(e);
        }

        try(ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ADMINS_FILE))) {
            oos.writeObject(admins);
        } catch (FileNotFoundException e) {
            System.out.println("Ошибка сохранения админов: " + e.getMessage());
            throw new RuntimeException(e);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения админов: " + e.getMessage());
            throw new RuntimeException(e);
        }

    }

    public boolean registerCustomer(String username, String password, float money) {
        if (customers.stream().anyMatch(customer -> customer.getUsername().equals(username))) {
            return false;
        }

        customers.add(new Customers(username, password, money));
        saveData();
        return true;
    }

    public boolean registerAdmin(String username, String password, String pin) {
        if (admins.stream().anyMatch(admin -> admin.getUsername().equals(username))) {
            return false;
        }
        admins.add(new Admin(username, password, pin));
        saveData();
        return true;
    }

    public Customers loginCustomer(String username, String password) {
        for (Customers customer : customers) {
            if (customer.getUsername().equals(username) && customer.getPassword().equals(password)) {
                return customer;
            }
        }
        return null;
    }

    public Admin loginAdmin(String username, String password, String pin) {
        for (Admin admin : admins) {
            if (admin.getUsername().equals(username) &&
                    admin.getPassword().equals(password) &&
                    admin.checkPin(pin)) {
                return admin;
            }
        }
        return null;
    }


    public void setCustomersList(List<Customers> newCustomers) {
        this.customers = newCustomers;
    }

    public void setAdminsList(List<Admin> newAdmins) {
        this.admins = newAdmins;
    }

    public List<Customers> getAllCustomers() {
        return customers;
    }

    public List<Admin> getAllAdmins() {
        return admins;
    }


}