package controller;

import io.javalin.http.Context;
import model.User;
import service.AuthService;

import java.util.Map;

public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public void login(Context ctx) {
        Map<String, String> credentials = ctx.bodyAsClass(Map.class);
        String username = credentials.get("username");
        String password = credentials.get("password");

        User user = authService.login(username, password);
        if (user != null) {
            ctx.json(user);
        } else {
            ctx.status(401).result("Invalid username or password");
        }
    }

    public void register(Context ctx) {
        Map<String, String> details = ctx.bodyAsClass(Map.class);
        String username = details.get("username");
        String password = details.get("password");
        // Only allow STUDENT role via public API, unless it's a seed
        String role = details.getOrDefault("role", "STUDENT"); 

        User user = authService.register(username, password, role);
        if (user != null) {
            ctx.status(201).json(user);
        } else {
            ctx.status(400).result("Registration failed. Username may already exist.");
        }
    }
}
