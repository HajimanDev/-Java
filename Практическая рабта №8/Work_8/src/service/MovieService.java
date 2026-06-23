package service;

import model.MovieModel;
import repository.MovieRepository;
import java.util.*;
import java.util.stream.Collectors;


public class MovieService {
    private MovieRepository movieRepository = new MovieRepository();

    public void addMovies(MovieModel movie){
        movieRepository.addMovies(movie);
    }

    public List<MovieModel> getAllMovie(){
        return movieRepository.getAllMovies();
    }

    public List<MovieModel> geetAfter2000(){
        return getAllMovie().stream().filter(movie -> movie.getYear() > 2000 && movie.getRating() > 8.0)
                .sorted(Comparator.comparing(MovieModel::getYear)).collect(Collectors.toList());
    }

    public List<MovieModel> getMoviesSortedByBoxOffice(){
        return getAllMovie().stream().sorted(Comparator.comparingDouble(MovieModel::getBoxOffice).reversed()).collect(Collectors.toList());
    }

    public Map<String,Double> getAverageRatingByGenre(){
        return getAllMovie().stream().collect(Collectors.groupingBy(MovieModel::getGenre,Collectors.averagingDouble(MovieModel::getRating)));
    }

    public String getTopDirector(){
        return getAllMovie()
                .stream()
                .filter(movie -> movie.getRating() > 7.0)
                .collect(Collectors.groupingBy(MovieModel::getDirector,Collectors.counting()))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Не найдено");
    }
}
