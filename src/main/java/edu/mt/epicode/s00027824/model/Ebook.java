package edu.mt.epicode.s00027824.model;

public class Ebook extends LibraryItem {
    private final String fileFormat;

    public Ebook(String title, String author, int year, String specificValue) {
        super(title, author, year);
        validateSpecific(specificValue);
        this.fileFormat = specificValue.trim();
    }

    public String getFileFormat() {
        return fileFormat;
    }

    @Override
    public String getType() {
        return "EBOOK";
    }

    @Override
    public String getSpecificValue() {
        return fileFormat;
    }

    @Override
    protected String formatSpecificDetail() {
        return fileFormat + " format";
    }

    @Override
    protected void validateSpecificValue(String value) {
        if (value.isBlank()) {
            throw new IllegalArgumentException("File format cannot be blank");
        }
    }
}
