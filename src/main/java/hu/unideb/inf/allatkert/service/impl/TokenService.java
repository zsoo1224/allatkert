package hu.unideb.inf.allatkert.service.impl;

import hu.unideb.inf.allatkert.data.entity.FelhasznaloEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT tokenek előállítása és ellenőrzése.
 * A titkos kulcs és a lejárati idő az application.properties-ben állítható.
 */
@Service
public class TokenService {

    private final SecretKey kulcs;
    private final long lejaratMs;

    public TokenService(@Value("${jwt.titok}") String titok,
                        @Value("${jwt.lejarat-perc}") long lejaratPerc) {
        this.kulcs = Keys.hmacShaKeyFor(Decoders.BASE64.decode(titok));
        this.lejaratMs = lejaratPerc * 60_000;
    }

    public String generateToken(FelhasznaloEntity felhasznalo) {
        Date most = new Date();
        return Jwts.builder()
                .subject(felhasznalo.getUsername())
                .claim("nev", felhasznalo.getNev())
                .claim("jogosultsagok", felhasznalo.jogNevek())
                .issuedAt(most)
                .expiration(new Date(most.getTime() + lejaratMs))
                .signWith(kulcs)
                .compact();
    }

    /** Hibás aláírás vagy lejárt token esetén JwtException-t dob. */
    private Claims claims(String token) {
        return Jwts.parser()
                .verifyWith(kulcs)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String token) {
        return claims(token).getSubject();
    }

    public boolean validateToken(String token, UserDetails user) {
        Claims c = claims(token);
        return c.getSubject().equals(user.getUsername())
                && c.getExpiration().after(new Date());
    }
}
