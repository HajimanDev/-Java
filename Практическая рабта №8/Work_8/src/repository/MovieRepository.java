
package repository;

import model.MovieModel;


import java.util.List;
import java.time.LocalDate;
import java.util.ArrayList;

public class MovieRepository {

    private List<MovieModel> movies = new ArrayList<>();

    public MovieRepository(){
        testDate();

    }

    public void testDate(){

        addMovies(new MovieModel("Побег из Шоушенка", "Фрэнк Дарабонт", LocalDate.of(1994, 9, 23), 9.3, "Драма", 58.3));

        addMovies(new MovieModel("Крёстный отец", "Фрэнсис Форд Коппола",
                LocalDate.of(1972, 3, 24), 9.2, "Криминал", 246.1));

        addMovies(new MovieModel("Тёмный рыцарь", "Кристофер Нолан",
                LocalDate.of(2008, 7, 18), 9.0, "Боевик", 1005.9));

        addMovies(new MovieModel("Криминальное чтиво", "Квентин Тарантино",
                LocalDate.of(1994, 10, 14), 8.9, "Криминал", 213.9));

        addMovies(new MovieModel(  "Властелин колец: Возвращение короля", "Питер Джексон",
                LocalDate.of(2003, 12, 17), 8.9, "Фэнтези", 1146.0));

        addMovies(new MovieModel("Форрест Гамп", "Роберт Земекис",
                LocalDate.of(1994, 7, 6), 8.8, "Драма", 678.2));

        addMovies(new MovieModel("Начало", "Кристофер Нолан",
                LocalDate.of(2010, 7, 16), 8.8, "Фантастика", 836.8));

        addMovies(new MovieModel("Матрица", "Лана Вачовски",
                LocalDate.of(1999, 3, 31), 8.7, "Фантастика", 467.2));

        addMovies(new MovieModel("Интерстеллар", "Кристофер Нолан",
                LocalDate.of(2014, 11, 7), 8.6, "Фантастика", 701.7));

        addMovies(new MovieModel("Зеленая книга", "Питер Фаррелли",
                LocalDate.of(2018, 11, 16), 8.2, "Драма", 321.8));

        addMovies(new MovieModel("Джокер", "Тодд Филлипс",
                LocalDate.of(2019, 10, 4), 8.4, "Триллер", 1074.0));

        addMovies(new MovieModel("Паразиты", "Пон Джун-хо",
                LocalDate.of(2019, 5, 30), 8.6, "Триллер", 258.5));

        addMovies(new MovieModel("Оппенгеймер", "Кристофер Нолан",
                LocalDate.of(2023, 7, 21), 8.5, "Биография", 975.0));

        addMovies(new MovieModel("Барби", "Грета Гервиг",
                LocalDate.of(2023, 7, 21), 7.1, "Комедия", 1446.0));

        addMovies(new MovieModel("Дюна: Часть вторая", "Дени Вильнев",
                LocalDate.of(2024, 3, 1), 8.6, "Фантастика", 711.8));



    }

    public void addMovies(MovieModel movie){
         movies.add(movie);
    }

    public List<MovieModel> getAllMovies(){
        return new ArrayList<>(movies);
    }
}
