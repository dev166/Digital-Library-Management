package library.model;

import java.util.ArrayList;
import java.util.List;

public class Book {
    private int bookId;
    private String title;
    private String subjectCategory;
    private int versionNumber;
    private int yearPublished;
    private Author author;
    private final List<BookContent> contents;

    public Book() {
        this.contents = new ArrayList<>();
    }

    public Book(int bookId, String title, String subjectCategory, int versionNumber, int yearPublished, Author author) {
        this.bookId = bookId;
        this.title = title;
        this.subjectCategory = subjectCategory;
        this.versionNumber = versionNumber;
        this.yearPublished = yearPublished;
        this.author = author;
        this.contents = new ArrayList<>();
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubjectCategory() {
        return subjectCategory;
    }

    public void setSubjectCategory(String subjectCategory) {
        this.subjectCategory = subjectCategory;
    }

    public int getVersionNumber() {
        return versionNumber;
    }

    public void setVersionNumber(int versionNumber) {
        this.versionNumber = versionNumber;
    }

    public int getYearPublished() {
        return yearPublished;
    }

    public void setYearPublished(int yearPublished) {
        this.yearPublished = yearPublished;
    }

    public Author getAuthor() {
        return author;
    }

    public void setAuthor(Author author) {
        this.author = author;
    }

    public List<BookContent> getContents() {
        return contents;
    }

    public void addContent(BookContent content) {
        if (content != null) {
            contents.add(content);
        }
    }

    public void updateVersion(int newVersion) {
        versionNumber = newVersion;
    }

    public String displayBookInfo() {
        String authorName = author == null ? "Unknown" : author.getFullName();
        return "Book ID: " + bookId
                + ", Title: " + title
                + ", Category: " + subjectCategory
                + ", Version: " + versionNumber
                + ", Year: " + yearPublished
                + ", Author: " + authorName;
    }
}
