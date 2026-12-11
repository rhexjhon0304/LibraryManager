package com.library.model;

public class Book extends LibraryItem {
    private String author;
    private String genre;

    public Book(String id, String title, int year, String author, String genre) {
        super(id, title, year);
        setAuthor(author);
        setGenre(genre);
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be blank");
        }
        this.author = author.trim();
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Genre cannot be blank");
        }
        this.genre = genre.trim();
    }

    @Override
    public String getDetails() {
        return "Type: Book\n"
                + "ID: " + getId() + "\n"
                + "Title: " + getTitle() + "\n"
                + "Author: " + author + "\n"
                + "Year: " + getYear() + "\n"
                + "Genre: " + genre + "\n"
                + "Status: " + getStatusLabel();
    }

    @Override
    public String toString() {
        return super.toString() + " | Author: " + author + " | Genre: " + genre;
    }
}