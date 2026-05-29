package edu.mt.epicode.s00027824.model;

public class Audiobook extends LibraryItem {
    private final int durationMinutes;

    public Audiobook(String title, String author, int year, String specificValue) {
        super(title, author, year);
        this.durationMinutes = parsePositiveInt(specificValue, "Duration");
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    @Override
    public String getType() {
        return "AUDIOBOOK";
    }

    @Override
    public String getSpecificValue() {
        return String.valueOf(durationMinutes);
    }

    @Override
    protected String formatSpecificDetail() {
        return durationMinutes + " minutes";
    }
}
