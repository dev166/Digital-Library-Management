package library.model;

import java.util.ArrayList;
import java.util.List;

public class Catalog {
    private int catalogId;
    private final List<Book> books;
    private final List<Author> authors;

    public Catalog() {
        this.books = new ArrayList<>();
        this.authors = new ArrayList<>();
    }

    public Catalog(int catalogId) {
        this.catalogId = catalogId;
        this.books = new ArrayList<>();
        this.authors = new ArrayList<>();
    }

    public int getCatalogId() {
        return catalogId;
    }

    public void setCatalogId(int catalogId) {
        this.catalogId = catalogId;
    }

    public List<Book> getBooks() {
        return books;
    }

    public List<Author> getAuthors() {
        return authors;
    }

    public void addBook(Book book) {
        if (book != null) {
            books.add(book);
        }
    }

    public void removeBook(Book book) {
        books.remove(book);
    }

    public void addAuthor(Author author) {
        if (author != null) {
            authors.add(author);
        }
    }

    public void removeAuthor(Author author) {
        authors.remove(author);
    }

    public Book searchBook(int bookId) {
        for (Book book : books) {
            if (book.getBookId() == bookId) {
                return book;
            }
        }
        return null;
    }

    public String displayCatalog() {
        return "Catalog ID: " + catalogId + ", Authors: " + authors.size() + ", Books: " + books.size();
    }
}
