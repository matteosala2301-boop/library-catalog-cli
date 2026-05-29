package edu.mt.epicode.s00027824.model;

public abstract class LibraryItem extends CatalogComponent {
    private final String author;
    private final int year;

    protected LibraryItem(String title, String author, int year) {
        super(title);
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be null or blank");
        }
        if (year < 0) {
            throw new IllegalArgumentException("Year cannot be negative");
        }
        this.author = author.trim();
        this.year = year;
    }

    public String getTitle() {
        return getName();
    }

    public String getAuthor() {
        return author;
    }

    public int getYear() {
        return year;
    }

    public abstract String getType();

    public abstract String getSpecificValue();

    /**
     * Template method: common layout with type-specific detail provided by subclasses.
     */
    public final String describe() {
        return getTitle() + " (" + getType() + ", " + getYear() + ") — " + formatSpecificDetail();
    }

    protected abstract String formatSpecificDetail();

    protected final void validateSpecific(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            throw new IllegalArgumentException("Specific value cannot be blank");
        }
        validateSpecificValue(rawValue.trim());
    }

    protected void validateSpecificValue(String value) {
        // default: no extra validation beyond blank check in validateSpecific()
    }

    protected final int parsePositiveInt(String rawValue, String fieldName) {
        if (rawValue == null || rawValue.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }
        int parsed;
        try {
            parsed = Integer.parseInt(rawValue.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a valid integer");
        }
        if (parsed <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
        return parsed;
    }
}
