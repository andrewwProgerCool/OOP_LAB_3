package app.domain;

public final class Magazine extends PrintedItem {
    private int issueNumber;
    private boolean monthly;

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        this.issueNumber = issueNumber;
    }

    public boolean isMonthly() {
        return monthly;
    }

    public void setMonthly(boolean monthly) {
        this.monthly = monthly;
    }

    @Override
    public String typeId() {
        return "magazine";
    }
}
