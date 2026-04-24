package app.domain;

import java.util.Objects;

public abstract class MediaItem {
    private String id = "";
    private String title = "";
    private String creator = "";
    private int year;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = Objects.requireNonNull(id);
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = Objects.requireNonNull(title);
    }

    public String getCreator() {
        return creator;
    }

    public void setCreator(String creator) {
        this.creator = Objects.requireNonNull(creator);
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public abstract String typeId();
}
