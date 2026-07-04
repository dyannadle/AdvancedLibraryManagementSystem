package util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import model.User;

import java.util.Date;

public class JwtUtil {
    // Read secret from environment variable for production, use fallback for local dev
    private static final String SECRET_KEY = System.getenv().getOrDefault("JWT_SECRET", "my_super_secret_library_key_for_jwt");
    private static final Algorithm algorithm = Algorithm.HMAC256(SECRET_KEY);
    private static final JWTVerifier verifier = JWT.require(algorithm).withIssuer("library-system").build();
    
    // 24 hours in milliseconds
    private static final long EXPIRATION_TIME = 86400000L;

    public static String generateToken(User user) {
        return JWT.create()
                .withIssuer("library-system")
                .withClaim("userId", user.getUserId())
                .withClaim("username", user.getUsername())
                .withClaim("role", user.getRole())
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .sign(algorithm);
    }

    public static DecodedJWT verifyToken(String token) {
        try {
            return verifier.verify(token);
        } catch (Exception e) {
            return null; // Invalid token
        }
    }
}
