package edu.mt.epicode.s00027824.model;

public class PaperBook extends LibraryItem {
    private final int pages;

    public PaperBook(String title, String author, int year, String specificValue) {
        super(title, author, year);
        this.pages = parsePositiveInt(specificValue, "Pages");
    }

    public int getPages() {
        return pages;
    }

    @Override
    public String getType() {
        return "PAPER";
    }

    @Override
    public String getSpecificValue() {
        return String.valueOf(pages);
    }

    @Override
    protected String formatSpecificDetail() {
        return pages + " pages";
    }
}
