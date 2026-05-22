package library.model;

public class BookContent {
    private int contentId;
    private String fileName;
    private String filePath;
    private double fileSize;

    public BookContent() {
    }

    public BookContent(int contentId, String fileName, String filePath, double fileSize) {
        this.contentId = contentId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.fileSize = fileSize;
    }

    public int getContentId() {
        return contentId;
    }

    public void setContentId(int contentId) {
        this.contentId = contentId;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public double getFileSize() {
        return fileSize;
    }

    public void setFileSize(double fileSize) {
        this.fileSize = fileSize;
    }

    public String openContent() {
        return "Opening content: " + fileName;
    }

    public String getContentType() {
        return "General";
    }
}
