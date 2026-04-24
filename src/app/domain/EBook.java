package app.domain;

import java.util.Objects;

public final class EBook extends DigitalItem {
    private String format = "";
    private boolean drmProtected;

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = Objects.requireNonNull(format);
    }

    public boolean isDrmProtected() {
        return drmProtected;
    }

    public void setDrmProtected(boolean drmProtected) {
        this.drmProtected = drmProtected;
    }

    @Override
    public String typeId() {
        return "ebook";
    }
}
