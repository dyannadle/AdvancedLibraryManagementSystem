package controller;

import io.javalin.http.Context;
import model.Book;
import service.LibraryService;

import java.util.List;

public class BookController {
    private final LibraryService libraryService;

    public BookController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    public void getAllBooks(Context ctx) {
        String keyword = ctx.queryParam("q");
        if (keyword != null && !keyword.isEmpty()) {
            List<Book> books = libraryService.searchBooks(keyword);
            ctx.json(books);
        } else {
            List<Book> books = libraryService.getAllBooks();
            ctx.json(books);
        }
    }

    public void addBook(Context ctx) {
        Book book = ctx.bodyAsClass(Book.class);
        libraryService.addNewBook(book);
        ctx.status(201).result("Book added successfully");
    }
}
