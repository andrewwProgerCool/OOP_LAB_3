package app.domain;

import java.util.Objects;


public final class Book extends PrintedItem {
    private String genre = "";
    private String isbn = "";

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = Objects.requireNonNull(genre);
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = Objects.requireNonNull(isbn);
    }

    @Override
    public String typeId() {
        return "book";
    }
}
