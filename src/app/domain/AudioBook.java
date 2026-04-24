package app.domain;

import java.util.Objects;

public final class AudioBook extends DigitalItem {
    private int durationMinutes;
    private String narrator = "";

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }


    public String getNarrator() {
        return narrator;
    }

    public void setNarrator(String narrator) {
        this.narrator = Objects.requireNonNull(narrator);
    }

    @Override
    public String typeId() {
        return "audiobook";
    }
}
