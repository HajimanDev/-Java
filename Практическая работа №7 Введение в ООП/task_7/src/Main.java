import java.util.*;
import java.io.*;

public class Main {
    private static List<Product> products = new ArrayList<>();
    private static Register_logic registerLogic = new Register_logic();
    private static Log_in_logic loginLogic = new Log_in_logic(registerLogic);
    private static Scanner scanner = new Scanner(System.in);
    private static final String PRODUCTS_FILE = "C:\\Users\\world\\OneDrive\\Рабочий стол\\инфа\\ОАИП Основы алгоритмизации и программирования\\java\\Практическая работа №7 Введение в ООП\\task_7\\data\\products.ser";
    private static final String PRODUCTS_BACKUP_FILE = "C:\\Users\\world\\OneDrive\\Рабочий стол\\инфа\\ОАИП Основы алгоритмизации и программирования\\java\\Практическая работа №7 Введение в ООП\\task_7\\data\\products_backup.ser";
    private static final String CUSTOMERS_BACKUP_FILE = "C:\\Users\\world\\OneDrive\\Рабочий стол\\инфа\\ОАИП Основы алгоритмизации и программирования\\java\\Практическая работа №7 Введение в ООП\\task_7\\data\\customers_backup.bin";
    private static final String ADMINS_BACKUP_FILE = "C:\\Users\\world\\OneDrive\\Рабочий стол\\инфа\\ОАИП Основы алгоритмизации и программирования\\java\\Практическая работа №7 Введение в ООП\\task_7\\data\\admins_backup.bin";

    public static void main(String[] args) {
        loadProducts();
        while (true) {
            if (!loginLogic.isAnyoneLoggedIn()) {
                showMainMenu();
            } else if (loginLogic.isAdminLoggedIn()) {
                showAdminMenu();
            } else {
                showCustomerMenu();
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void loadProducts() {
        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(PRODUCTS_FILE))) {
            products = (List<Product>) ois.readObject();
        } catch (FileNotFoundException e) {
            products = new ArrayList<>();
            products.add(new Product("Наполеон", "Торты", 650, 5));
            products.add(new Product("Эклер", "Пирожные", 120, 10));
            products.add(new Product("Чизкейк", "Торты", 520, 3));
            saveProducts();

        } catch (IOException | ClassCastException e) {
            products = new ArrayList<>();
            products.add(new Product("Наполеон", "Торты", 650, 5));
            products.add(new Product("Эклер", "Пирожные", 120, 10));
            products.add(new Product("Чизкейк", "Торты", 520, 3));
            saveProducts();
        } catch (ClassNotFoundException e) {
            System.out.println("Произошла ошибка со стороны программы");
            throw new RuntimeException(e);
        }
    }

    private static void saveProducts() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(PRODUCTS_FILE))){
            oos.writeObject(products);
        } catch (FileNotFoundException e) {
            System.out.println("Ошибка сохранения товаров: " + e.getMessage());
            throw new RuntimeException(e);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения товаров: " + e.getMessage());

            throw new RuntimeException(e);
        }
    }

    private static void showMainMenu() {
        System.out.println("\n=== КОНДИТЕРСКАЯ ===");
        System.out.println("1) Войти как покупатель");
        System.out.println("2) Войти как администратор");
        System.out.println("3) Регистрация покупателя");
        System.out.println("4) Регистрация администратора");
        System.out.println("5) Откат последнего действия");
        System.out.println("0) Выход");
        System.out.print("Выберите: ");

        int choice = getIntInput();
        switch (choice) {
            case 1:
                loginCustomer();
                break;
            case 2:
                loginAdmin();
                break;
            case 3:
                registerCustomer();
                break;
            case 4:
                registerAdmin();
                break;
            case 5:
                rezervFile();
                break;
            case 0:
                registerLogic.saveData();
                saveProducts();
                System.out.println("До свидания!");
                System.exit(0);
            default: System.out.println("Неверный выбор!");
        }
    }

    private static void registerCustomer() {
        backupCustomers();
        System.out.print("Имя пользователя: ");
        String username = scanner.nextLine();
        System.out.print("Пароль: ");
        String password = scanner.nextLine();
        float money = getValidIntInput("Начальный баланс: ");
        scanner.nextLine();

        if (registerLogic.registerCustomer(username, password, money)) {
            System.out.println("Регистрация успешна!");
        } else {
            System.out.println("Имя уже занято!");
        }
    }

    private static void registerAdmin() {
        backupAdmins();
        System.out.print("Имя пользователя: ");
        String username = scanner.nextLine();
        System.out.print("Пароль: ");
        String password = scanner.nextLine();
        System.out.print("PIN код (4 цифры): ");
        String pin = scanner.nextLine();

        if (pin.matches("\\d{4}") && registerLogic.registerAdmin(username, password, pin)) {
            System.out.println("Регистрация успешна!");
        } else {
            System.out.println("Имя уже занято или неверный PIN!");
        }
    }

    private static void loginCustomer() {
        System.out.print("Имя пользователя: ");
        String username = scanner.nextLine();
        System.out.print("Пароль: ");
        String password = scanner.nextLine();

        if (loginLogic.loginAsCustomer(username, password)) {
            System.out.println("Добро пожаловать, " + username + "!");
        } else {
            System.out.println("Неверные данные!");
        }
    }

    private static void loginAdmin() {
        System.out.print("Имя пользователя: ");
        String username = scanner.nextLine();
        System.out.print("Пароль: ");
        String password = scanner.nextLine();
        System.out.print("PIN: ");
        String pin = scanner.nextLine();

        if (loginLogic.loginAsAdmin(username, password, pin)) {
            System.out.println("Добро пожаловать, администратор " + username + "!");
        } else {
            System.out.println("Неверные данные!");
        }
    }

    private static void showCustomerMenu() {
        Customers customer = loginLogic.getCurrentCustomer();
        System.out.println("\n=== МЕНЮ ПОКУПАТЕЛЯ ===");
        System.out.println(" МНФОРМАЦИЯ " + customer);
        System.out.println("1) Посмотреть товары");
        System.out.println("2) Купить товар");
        System.out.println("3) Откат последнего действия");
        System.out.println("0) Выйти");
        System.out.print("Выберите: ");

        int choice = getIntInput();
        switch (choice) {
            case 1:
                viewProducts();
                break;
            case 2:
                buyProduct();
                break;
            case 3:
                rezervFile();
                break;
            case 0:
                registerLogic.saveData();
                loginLogic.logout();
                break;
            default: System.out.println("Неверный выбор!");
        }
    }

    private static void showAdminMenu() {
        Admin admin = loginLogic.getCurrentAdmin();
        System.out.println("\n=== МЕНЮ АДМИНИСТРАТОРА ===");
        System.out.println("Информация " + admin);
        System.out.println("1) Посмотреть товары");
        System.out.println("2) Добавить товар");
        System.out.println("3) Удалить товар");
        System.out.println("4) Редактировать товар");
        System.out.println("5) Откат последнего действия");
        System.out.println("0) Выйти");
        System.out.print("Выберите: ");

        int choice = getIntInput();
        switch (choice) {
            case 1:
                viewProducts();
                break;
            case 2:
                addProduct();
                break;
            case 3:
                deleteProduct();
                break;
            case 4:
                editProduct();
                break;
            case 5:
                rezervFile();
                break;
            case 0:
                saveProducts();
                loginLogic.logout();
                break;
            default: System.out.println("Неверный выбор!");
        }
    }

    private static void viewProducts() {
        System.out.println("\n=== ТОВАРЫ ===");
        if (products.isEmpty()) {
            System.out.println("Список пуст");
            return;
        }
        for (int i = 0; i < products.size(); i++) {
            System.out.println((i + 1) + ". " + products.get(i));
        }
    }

    private static void addProduct() {
        saveBackUp();

        System.out.print("Название: ");
        String name = scanner.nextLine();
        System.out.print("Категория: ");
        String category = scanner.nextLine();
        double price = getValidDoubleInput("Цена: ");
        int quantity = getValidIntInput("Количество: ");
        scanner.nextLine();

        Product product = new Product(name, category, price, quantity);
        products.add(product);
        saveProducts();
        System.out.println("Товар добавлен! ID: " + product.getId());
    }

    private static double getValidDoubleInput(String prompt) {

        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextDouble()) {
                double value = scanner.nextDouble();
                if (value >= 0) {
                    return value;
                } else {
                    System.out.println("Значение не может быть отрицательным!");
                }
            } else {
                System.out.println("Ошибка! Введите число (например: 99.99)");
                scanner.next();
            }
        }
    }

    private static int getValidIntInput(String prompt) {

        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();
                if (value >= 0) {
                    return value;
                } else {
                    System.out.println("Значение не может быть отрицательным!");
                }
            } else {
                System.out.println("Ошибка! Введите целое число");
                scanner.next();
            }
        }
    }

    private static void deleteProduct() {
        saveBackUp();

        viewProducts();
        if (products.isEmpty()) return;

        System.out.print("Введите номер товара для удаления: ");
        int num = getIntInput() - 1;

        if (num >= 0 && num < products.size()) {
            Product removed = products.remove(num);
            saveProducts();
            System.out.println("Товар " + removed.getId() + " удален!");
        } else {
            System.out.println("Неверный номер!");
        }
    }

    private static void editProduct() {
        saveBackUp();

        viewProducts();
        if (products.isEmpty()) return;

        System.out.print("Введите номер товара для редактирования: ");
        int num = getIntInput() - 1;

        if (num >= 0 && num < products.size()) {
            Product p = products.get(num);
            System.out.println("Редактирование: " + p.getId());

            System.out.print("Новое название (" + p.getName() + "): ");
            String name = scanner.nextLine();
            if (!name.isEmpty()) p.setName(name);

            System.out.print("Новая категория (" + p.getCategory() + "): ");
            String cat = scanner.nextLine();
            if (!cat.isEmpty()) p.setCategory(cat);

            System.out.print("Новая цена (" + p.getPrice() + "): ");
            String priceStr = scanner.nextLine();
            if (!priceStr.isEmpty()) p.setPrice(Double.parseDouble(priceStr));

            System.out.print("Новое количество (" + p.getQuantity() + "): ");
            String qtyStr = scanner.nextLine();
            if (!qtyStr.isEmpty()) p.setQuantity(Integer.parseInt(qtyStr));

            saveProducts();
            System.out.println("Товар обновлен!");
        } else {
            System.out.println("Неверный номер!");
        }
    }

    private static void buyProduct() {
        saveBackUp();

        viewProducts();
        if (products.isEmpty()) return;

        System.out.print("Введите номер товара для покупки: ");
        int num = getIntInput() - 1;

        if (num >= 0 && num < products.size()) {
            Product p = products.get(num);
            System.out.print("Количество: ");
            int amount = getIntInput();

            Customers customer = loginLogic.getCurrentCustomer();
            float totalCost = (float)(p.getPrice() * amount);

            if (amount <= 0) {
                System.out.println("Некорректное количество!");
            } else if (amount > p.getQuantity()) {
                System.out.println("Недостаточно товара! Доступно: " + p.getQuantity());
            } else if (customer.getMoney() < totalCost) {
                System.out.println("Недостаточно средств! Нужно: " + totalCost +
                        ", есть: " + customer.getMoney());
            } else {
                p.reduceQuantity(amount);
                customer.spendMoney(totalCost);
                saveProducts();
                registerLogic.saveData();
                System.out.println("Покупка совершена!");
                System.out.println("Товар: " + p.getName() + " x" + amount);
                System.out.println("Потрачено: " + totalCost + " руб");
                System.out.println("Остаток: " + customer.getMoney() + " руб");
            }
        } else {
            System.out.println("Неверный номер!");
        }
    }

    private static void rezervFile(){
        System.out.println("\n=== ОТКАТ ПОСЛЕДНЕГО ДЕЙСТВИЯ ===");
        System.out.println("1) Откат изменения товаров");
        System.out.println("2) Откат регистрации покупателя");
        System.out.println("3) Откат регистрации администратора");
        System.out.println("0) Назад");
        System.out.print("Выберите: ");
        int choice = getIntInput();
        switch (choice) {
            case 1:
                backUpFile();
                break;
            case 2:
                undoCustomerRegistration();
                break;
            case 3:
                undoAdminRegistration();
                break;
            case 0:
                break;
            default:
                System.out.println("Неверный выбор!");
        }
    }

    private static void backUpFile(){
        try(ObjectInputStream ois = new ObjectInputStream( new FileInputStream(PRODUCTS_BACKUP_FILE))) {
            products = (List<Product>) ois.readObject();
            saveProducts();
            System.out.println("Последнее действие отменено");
        } catch (FileNotFoundException e) {
            System.out.println("Еще нет действий для отката");
            throw new RuntimeException(e);
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка со стороны программы");
            throw new RuntimeException(e);
        }
    }

    private static void saveBackUp(){
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(PRODUCTS_BACKUP_FILE))){
            oos.writeObject(products);
        } catch (FileNotFoundException e) {
            System.out.println("Ошибка создания резервной копии: " + e.getMessage());
            throw new RuntimeException(e);
        } catch (IOException e) {
            System.out.println("Ошибка создания резервной копии: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private static void backupCustomers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(CUSTOMERS_BACKUP_FILE))) {
            oos.writeObject(new ArrayList<>(registerLogic.getAllCustomers()));
        } catch (IOException e) {
            System.out.println("Ошибка создания резервной копии покупателей: " + e.getMessage());
        }
    }

    private static void backupAdmins() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ADMINS_BACKUP_FILE))) {
            oos.writeObject(new ArrayList<>(registerLogic.getAllAdmins()));
        } catch (IOException e) {
            System.out.println("Ошибка создания резервной копии администраторов: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void undoCustomerRegistration() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(CUSTOMERS_BACKUP_FILE))) {
            List<Customers> restoredCustomers = (List<Customers>) ois.readObject();
            registerLogic.setCustomersList(restoredCustomers);
            registerLogic.saveData();
            System.out.println("✓ Регистрация покупателя отменена!");
        } catch (FileNotFoundException e) {
            System.out.println("Нет резервной копии покупателей!");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка восстановления: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void undoAdminRegistration() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ADMINS_BACKUP_FILE))) {
            List<Admin> restoredAdmins = (List<Admin>) ois.readObject();
            registerLogic.setAdminsList(restoredAdmins);
            registerLogic.saveData();
            System.out.println("✓ Регистрация администратора отменена!");
        } catch (FileNotFoundException e) {
            System.out.println("Нет резервной копии администраторов!");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка восстановления: " + e.getMessage());
        }
    }

    private static int getIntInput() {
        try {
            int value = scanner.nextInt();
            scanner.nextLine();
            return value;
        } catch (InputMismatchException e) {
            scanner.nextLine();
            return -1;
        }
    }
}