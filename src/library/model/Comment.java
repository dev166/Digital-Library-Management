package library.model;

public class Comment {
    private int commentId;
    private Viewer viewer;
    private Book book;
    private String message;
    private String commentDate;

    public Comment() {
    }

    public Comment(int commentId, Viewer viewer, Book book, String message, String commentDate) {
        this.commentId = commentId;
        this.viewer = viewer;
        this.book = book;
        this.message = message;
        this.commentDate = commentDate;
    }

    public int getCommentId() {
        return commentId;
    }

    public void setCommentId(int commentId) {
        this.commentId = commentId;
    }

    public Viewer getViewer() {
        return viewer;
    }

    public void setViewer(Viewer viewer) {
        this.viewer = viewer;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCommentDate() {
        return commentDate;
    }

    public void setCommentDate(String commentDate) {
        this.commentDate = commentDate;
    }

    public String displayComment() {
        return "Comment ID: " + commentId + ", Message: " + message + ", Date: " + commentDate;
    }
}
