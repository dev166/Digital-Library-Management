package library.model;

public class PdfContent extends BookContent {
    public PdfContent() {
    }

    public PdfContent(int contentId, String fileName, String filePath, double fileSize) {
        super(contentId, fileName, filePath, fileSize);
    }

    @Override
    public String openContent() {
        return "Opening PDF content: " + getFileName();
    }

    @Override
    public String getContentType() {
        return "PDF";
    }
}
