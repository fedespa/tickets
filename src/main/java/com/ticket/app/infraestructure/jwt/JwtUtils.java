package com.ticket.app.infraestructure.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.ticket.app.modules.auth.dto.TokenUser;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtils {

    private final static long expirationTime = 21600000;
    private final String key = "secret";
    private final String issuer = "SYSTEM";

    public String generateToken(TokenUser user) {
        Algorithm algorithm = Algorithm.HMAC256(key);

        long now = System.currentTimeMillis();
        Date expiryDate = new Date(now + expirationTime);

        return JWT.create()
                .withIssuer(this.issuer)
                .withIssuedAt(new Date())
                .withExpiresAt(expiryDate)
                .withJWTId(UUID.randomUUID().toString())
                .withNotBefore(new Date())
                .withClaim("email", user.email())
                .withClaim("verified", user.verified())
                .withSubject(user.id().toString())
                .sign(algorithm);
    }

    public DecodedJWT validateToken(String token) {
        Algorithm algorithm = Algorithm.HMAC256(key);

        JWTVerifier verifier = JWT.require(algorithm)
                .withIssuer(this.issuer)
                .build();

        DecodedJWT jwt = verifier.verify(token);

        return jwt;
    }

    public String extractId(DecodedJWT token) {
        return token.getSubject();
    }

}
