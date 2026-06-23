import model.MovieModel;
import service.MovieService;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final String SEPARATOR = "=".repeat(60);
    private static Scanner scanner = new Scanner(System.in);
    private static MovieService movieService = new MovieService();
    private static DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static void main(String[] args) {
        while (true) {
            showMenu();

            System.out.print("Выберите пункт: ");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    addMovieManually();
                    break;
                case 2:
                    task1();
                    break;
                case 3:
                    task2();
                    break;
                case 4:
                    task3();
                    break;
                case 5:
                    task4();
                    break;
                case 6:
                    showAllMovies();
                    break;
                case 0:
                    System.out.println("Программа закрыта!");
                    scanner.close();

                    System.exit(0);

                    break;
                default:
                    System.out.println("Неверный выбор.");
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("ДАННЫК О ФИЛЬМАХ");
        System.out.println(SEPARATOR);
        System.out.println("1. Добавить фильм");
        System.out.println("2. Фильмы после 2000 года с рейтингом > 8.0");
        System.out.println("3. Средний рейтинг по жанрам");
        System.out.println("4. Режиссер с наибольшим количеством фильмов (рейтинг > 7.0)");
        System.out.println("5. Фильмы по кассовым сборам (убывание)");
        System.out.println("6. Показать все фильмы");
        System.out.println("0. Выход");
        System.out.println(SEPARATOR);
    }

    private static void addMovieManually() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("ДОБАВЛЕНИЕ НОВОГО ФИЛЬМА");
        System.out.println(SEPARATOR);

        System.out.print("Название фильма: ");
        String title = scanner.nextLine();

        System.out.print("Режиссер: ");
        String director = scanner.nextLine();

        LocalDate releaseDate = getDateInput("Дата релиза (ДД.ММ.ГГГГ): ");

        double rating = getDoubleInput("Рейтинг (0-10): ");

        System.out.print("Жанр: ");
        String genre = scanner.nextLine();

        double boxOffice = getDoubleInput("Кассовые сборы (млн $): ");

        MovieModel movie = new MovieModel(title, director, releaseDate, rating, genre, boxOffice);
        movieService.addMovies(movie);

        System.out.println("\nФильм \"" + title + "\" успешно добавлен!");
    }

    private static LocalDate getDateInput(String prompt) {
        while (true) {
            try {

                System.out.print(prompt);
                String dateStr = scanner.nextLine();
                return LocalDate.parse(dateStr, dateFormatter);

            } catch (Exception e) {
                System.out.println("Ошибка! Введите дату в формате ДД.ММ.ГГГГ (например, 22.02.2022)");
            }
        }
    }

    private static double getDoubleInput(String prompt) {
        while (true) {
            try {

                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine());

            } catch (Exception e) {
                System.out.println("Ошибка! Введите число");

            }
        }
    }

    private static void task1() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("ФИЛЬМЫ ПОСЛЕ 2000 ГОДА С РЕЙТИНГОМ ВЫШЕ 8.0:");

        System.out.println(SEPARATOR);

        List<MovieModel> movies = movieService.geetAfter2000();

        if (movies.isEmpty()) {

            System.out.println("Фильмы не найдены");

        } else {

            movies.forEach(System.out::println);
        }
    }

    private static void task2() {

        System.out.println("\n" + SEPARATOR);
        System.out.println("СРЕДНИЙ РЕЙТИНГ ПО ЖАНРАМ:");
        System.out.println(SEPARATOR);

        Map<String, Double> avgRating = movieService.getAverageRatingByGenre();

        avgRating
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(entry -> System.out.printf("%-15s -> %.2f%n",entry.getKey(), entry.getValue()));
    }

    private static void task3() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("РЕЖИССЕР С НАИБОЛЬШИМ КОЛИЧЕСТВОМ ФИЛЬМОВ (РЕЙТИНГ > 7.0):");
        System.out.println(SEPARATOR);

        String topDirector = movieService.getTopDirector();

        System.out.println("Режиссер: " + topDirector);
    }

    private static void task4() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("ФИЛЬМЫ ПО КАССОВЫМ СБОРАМ (УБЫВАНИЕ):");
        System.out.println(SEPARATOR);

        List<MovieModel> movies = movieService.getMoviesSortedByBoxOffice();

        movies.forEach(movie -> System.out.printf("%-35s | %-12s | Сборы: $%.1f млн%n",
                movie.getTitle(), movie.getGenre(), movie.getBoxOffice()));
    }

    private static void showAllMovies() {
        System.out.println("\n" + SEPARATOR);
        System.out.println("ВСЕ ФИЛЬМЫ В БАЗЕ:");
        System.out.println(SEPARATOR);

        List<MovieModel> movies = movieService.getMoviesSortedByBoxOffice();

        if (movies.isEmpty()) {
            System.out.println("Фильмов нет");

        } else {
            
            for (int i = 0; i < movies.size(); i++) {
                System.out.println((i + 1) + ". " + movies.get(i));
            }
            System.out.println("\nВсего фильмов: " + movies.size());
        }
    }
}