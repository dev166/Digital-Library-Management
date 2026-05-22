package library.model;

public class Share {
    private int shareId;
    private Viewer viewer;
    private Book book;
    private String platform;
    private String shareDate;

    public Share() {
    }

    public Share(int shareId, Viewer viewer, Book book, String platform, String shareDate) {
        this.shareId = shareId;
        this.viewer = viewer;
        this.book = book;
        this.platform = platform;
        this.shareDate = shareDate;
    }

    public int getShareId() {
        return shareId;
    }

    public void setShareId(int shareId) {
        this.shareId = shareId;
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

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getShareDate() {
        return shareDate;
    }

    public void setShareDate(String shareDate) {
        this.shareDate = shareDate;
    }
}
