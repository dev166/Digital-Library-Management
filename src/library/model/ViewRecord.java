package library.model;

public class ViewRecord {
    private int viewId;
    private Viewer viewer;
    private Book book;
    private String viewDate;

    public ViewRecord() {
    }

    public ViewRecord(int viewId, Viewer viewer, Book book, String viewDate) {
        this.viewId = viewId;
        this.viewer = viewer;
        this.book = book;
        this.viewDate = viewDate;
    }

    public int getViewId() {
        return viewId;
    }

    public void setViewId(int viewId) {
        this.viewId = viewId;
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

    public String getViewDate() {
        return viewDate;
    }

    public void setViewDate(String viewDate) {
        this.viewDate = viewDate;
    }
}
