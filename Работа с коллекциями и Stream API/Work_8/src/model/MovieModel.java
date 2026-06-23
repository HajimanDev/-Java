package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MovieModel {
    private String title;
    private String director;
    private LocalDate releaseYear;
    private double rating;
    private String genre;
    private double boxOffice;


    public MovieModel(String title, String director, LocalDate releaseYear, double rating, String genre, double boxOffice){

        this.title = title;
        this.director = director;
        this.releaseYear = releaseYear;
        this.rating =rating;
        this.genre = genre;
        this.boxOffice = boxOffice;
    }

    public String getTitle(){
        return title;
    }

    public void setTitle(String title){
        this.title = title;
    }

    public String getDirector(){
        return director;
    }

    public void setDirector(String director){
        this.director = director;
    }

    public LocalDate getReleaseYear(){
        return releaseYear;
    }
    public void setReleaseYear(LocalDate releaseYear){
        this.releaseYear = releaseYear;
    }

    public int getYear(){
        return releaseYear.getYear();
    }

    public void seYear(int year){
        this.releaseYear = LocalDate.of(year, 1, 1);
    }

    public double getRating() {
        return rating;
    }

    public double getBoxOffice() {
        return boxOffice;
    }

    public String getGenre() {
        return genre;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public void setBoxOffice(double boxOffice) {
        this.boxOffice = boxOffice;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    @Override
    public String toString(){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        return String.format("Фильм: %s | Режиссер: %s | Дата: %s | Рейтинг: %.1f | Жанр: %s | Сборы: $%.2f",
                title, director, releaseYear.format(formatter), rating, genre, boxOffice);
    }
}


