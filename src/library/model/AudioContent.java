package library.model;

public class AudioContent extends BookContent {
    public AudioContent() {
    }

    public AudioContent(int contentId, String fileName, String filePath, double fileSize) {
        super(contentId, fileName, filePath, fileSize);
    }

    @Override
    public String openContent() {
        return "Opening audio content: " + getFileName();
    }

    @Override
    public String getContentType() {
        return "AUDIO";
    }
}
