package library.model;

public class Membership {
    private int membershipId;
    private String startDate;
    private String endDate;
    private String status;
    private Viewer viewer;

    public Membership() {
    }

    public Membership(int membershipId, String startDate, String endDate, String status) {
        this.membershipId = membershipId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    public Membership(int membershipId, String startDate, String endDate, String status, Viewer viewer) {
        this(membershipId, startDate, endDate, status);
        this.viewer = viewer;
    }

    public int getMembershipId() {
        return membershipId;
    }

    public void setMembershipId(int membershipId) {
        this.membershipId = membershipId;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Viewer getViewer() {
        return viewer;
    }

    public void setViewer(Viewer viewer) {
        this.viewer = viewer;
    }

    public void activate() {
        status = "Active";
    }

    public void suspend() {
        status = "Suspended";
    }
}
