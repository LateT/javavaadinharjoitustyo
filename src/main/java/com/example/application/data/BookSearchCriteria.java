package com.example.application.data;

import java.time.LocalDate;

public class BookSearchCriteria {

    private String name;
    private String author;
    private String isbn;
    private LocalDate publicationDateFrom;
    private LocalDate publicationDateTo;
    private String nameOrAuthor;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public LocalDate getPublicationDateFrom() { return publicationDateFrom; }
    public void setPublicationDateFrom(LocalDate from) { this.publicationDateFrom = from; }

    public LocalDate getPublicationDateTo() { return publicationDateTo; }
    public void setPublicationDateTo(LocalDate to) { this.publicationDateTo = to; }

    public String getNameOrAuthor() { return nameOrAuthor; }
    public void setNameOrAuthor(String nameOrAuthor) { this.nameOrAuthor = nameOrAuthor; }
}