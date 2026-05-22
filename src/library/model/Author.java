package library.model;

public class Author extends Person {
    private int authorId;
    private String title;

    public Author() {
    }

    public Author(int authorId, String fullName, String title) {
        super(fullName);
        this.authorId = authorId;
        this.title = title;
    }

    public int getAuthorId() {
        return authorId;
    }

    public void setAuthorId(int authorId) {
        this.authorId = authorId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String displayInfo() {
        return "Author ID: " + authorId + ", " + super.displayInfo() + ", Title: " + title;
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
