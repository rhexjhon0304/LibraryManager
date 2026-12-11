package com.library.service;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import java.util.ArrayList;
import java.util.List;

public class Library {
    private final ArrayList<LibraryItem> items = new ArrayList<>();

    public void add(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot add a null item");
        }
        for (LibraryItem current : items) {
            if (current.getId().equalsIgnoreCase(item.getId())) {
                throw new IllegalArgumentException("Duplicate ID: " + item.getId());
            }
        }
        items.add(item);
    }

    public boolean remove(String id) {
        if (id == null) {
            return false;
        }
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId().equalsIgnoreCase(id.trim())) {
                items.remove(i);
                return true;
            }
        }
        return false;
    }

    public boolean update(String id, String title, int year, String authorOrIssue, String genre) {
        LibraryItem item = findById(id);
        if (item == null) {
            return false;
        }
        item.setTitle(title);
        item.setYear(year);
        if (item instanceof Book) {
            Book b = (Book) item;
            b.setAuthor(authorOrIssue);
            if (genre != null && !genre.trim().isEmpty()) {
                b.setGenre(genre);
            }
        } else if (item instanceof Magazine) {
            Magazine m = (Magazine) item;
            m.setIssueNumber(authorOrIssue);
        }
        return true;
    }

    public LibraryItem findById(String id) {
        if (id == null) {
            return null;
        }
        for (LibraryItem item : items) {
            if (item.getId().equalsIgnoreCase(id.trim())) {
                return item;
            }
        }
        return null;
    }

    public List<LibraryItem> getAll() {
        return new ArrayList<>(items);
    }

    public List<LibraryItem> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }
        String query = keyword.trim().toLowerCase();
        List<LibraryItem> found = new ArrayList<>();
        for (LibraryItem item : items) {
            boolean matchesTitle = item.getTitle().toLowerCase().contains(query);
            boolean matchesAuthor = false;
            if (item instanceof Book) {
                matchesAuthor = ((Book) item).getAuthor().toLowerCase().contains(query);
            }
            if (matchesTitle || matchesAuthor) {
                found.add(item);
            }
        }
        return found;
    }
}