package library.model;

public class Like {
    private int likeId;
    private Viewer viewer;
    private Book book;
    private String likeDate;

    public Like() {
    }

    public Like(int likeId, Viewer viewer, Book book, String likeDate) {
        this.likeId = likeId;
        this.viewer = viewer;
        this.book = book;
        this.likeDate = likeDate;
    }

    public int getLikeId() {
        return likeId;
    }

    public void setLikeId(int likeId) {
        this.likeId = likeId;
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

    public String getLikeDate() {
        return likeDate;
    }

    public void setLikeDate(String likeDate) {
        this.likeDate = likeDate;
    }
}
