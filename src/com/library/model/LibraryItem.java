package com.library.model;

import java.time.Year;

public abstract class LibraryItem implements Borrowable {
    private String id;
    private String title;
    private int year;
    private boolean borrowed;
    private String borrowerName;

    protected LibraryItem(String id, String title, int year) {
        setId(id);
        setTitle(title);
        setYear(year);
        this.borrowed = false;
        this.borrowerName = "";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID is required");
        }
        this.id = id.trim();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be blank");
        }
        this.title = title.trim();
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        int now = Year.now().getValue();
        if (year < 1450 || year > now) {
            throw new IllegalArgumentException("Year must be between 1450 and " + now);
        }
        this.year = year;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    @Override
    public void borrow(String name) {
        if (borrowed) {
            throw new IllegalStateException("Already borrowed by " + borrowerName);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Enter a borrower name");
        }
        borrowerName = name.trim();
        borrowed = true;
    }

    @Override
    public void returnItem() {
        if (!borrowed) {
            throw new IllegalStateException("Item is already available");
        }
        borrowed = false;
        borrowerName = "";
    }

    public String getStatusLabel() {
        if (borrowed) {
            return "Borrowed (" + borrowerName + ")";
        }
        return "Available";
    }

    public abstract String getDetails();

    @Override
    public String toString() {
        return id + " - " + title + " (" + year + ") [" + getStatusLabel() + "]";
    }
}