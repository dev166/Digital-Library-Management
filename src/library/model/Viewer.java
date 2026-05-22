package library.model;

import library.interfaces.Interactable;

public class Viewer extends Person implements Interactable {
    private int viewerId;
    private String gmailAddress;

    public Viewer() {
    }

    public Viewer(int viewerId, String fullName, String gmailAddress) {
        super(fullName);
        this.viewerId = viewerId;
        this.gmailAddress = gmailAddress;
    }

    public int getViewerId() {
        return viewerId;
    }

    public void setViewerId(int viewerId) {
        this.viewerId = viewerId;
    }

    public String getGmailAddress() {
        return gmailAddress;
    }

    public void setGmailAddress(String gmailAddress) {
        this.gmailAddress = gmailAddress;
    }

    @Override
    public void commentBook() {
    }

    @Override
    public void likeBook() {
    }

    @Override
    public void shareBook() {
    }

    @Override
    public void viewBook() {
    }

    @Override
    public String displayInfo() {
        return "Viewer ID: " + viewerId + ", " + super.displayInfo() + ", Gmail: " + gmailAddress;
    }
}
