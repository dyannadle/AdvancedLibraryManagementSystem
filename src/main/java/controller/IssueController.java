package controller;

import exception.LibraryException;
import io.javalin.http.Context;
import model.IssueRecord;
import service.LibraryService;

import java.util.List;
import java.util.Map;

public class IssueController {
    private final LibraryService libraryService;

    public IssueController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    public void getAllIssues(Context ctx) {
        List<IssueRecord> issues = libraryService.getAllIssues();
        ctx.json(issues);
    }

    public void getStudentIssues(Context ctx) {
        String param = ctx.pathParam("userId");
        if (param == null || param.isEmpty()) {
            ctx.status(400).result("Missing userId parameter");
            return;
        }
        int userId = Integer.parseInt(param);
        List<IssueRecord> issues = libraryService.getStudentIssues(userId);
        ctx.json(issues);
    }

    public void issueBook(Context ctx) {
        Integer userId = ctx.attribute("userId");
        if (userId == null) {
            ctx.status(401).result("Unauthorized: No user context found");
            return;
        }
        
        Map<String, Integer> request = ctx.bodyAsClass(Map.class);
        if (request == null || !request.containsKey("bookId")) {
            ctx.status(400).result("Bad Request: 'bookId' is required.");
            return;
        }
        int bookId = request.get("bookId");

        try {
            libraryService.issueBook(userId, bookId);
            ctx.status(201).result("Book issued successfully");
        } catch (LibraryException e) {
            ctx.status(400).result(e.getMessage());
        }
    }

    public void returnBook(Context ctx) {
        Map<String, Integer> request = ctx.bodyAsClass(Map.class);
        if (request == null || !request.containsKey("issueId")) {
            ctx.status(400).result("Bad Request: 'issueId' is required.");
            return;
        }
        int issueId = request.get("issueId");

        try {
            libraryService.returnBook(issueId);
            ctx.result("Book returned successfully");
        } catch (LibraryException e) {
            ctx.status(400).result(e.getMessage());
        }
    }
}
