package library.model;

public class PptContent extends BookContent {
    public PptContent() {
    }

    public PptContent(int contentId, String fileName, String filePath, double fileSize) {
        super(contentId, fileName, filePath, fileSize);
    }

    @Override
    public String openContent() {
        return "Opening PPT content: " + getFileName();
    }

    @Override
    public String getContentType() {
        return "PPT";
    }
}
