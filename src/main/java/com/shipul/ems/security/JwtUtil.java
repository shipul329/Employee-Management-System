package com.shipul.ems.security;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {
    private final SecretKey key;
    private final long expiration;
    public JwtUtil(@Value("${ems.jwt.secret:}") String secret,@Value("${ems.jwt.minutes:60}") long minutes){
        if(minutes<1||minutes>1440)throw new IllegalArgumentException("JWT lifetime must be between 1 and 1440 minutes.");
        key=secret.isBlank()?Keys.secretKeyFor(SignatureAlgorithm.HS256):Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        expiration=minutes*60_000;
    }
    public String extractUsername(String token){
        return Jwts.parserBuilder().setSigningKey(key).requireIssuer("ems").build().parseClaimsJws(token).getBody().getSubject();
    }
    public String generateToken(UserDetails user){
        long now=System.currentTimeMillis();
        return Jwts.builder().setIssuer("ems").setSubject(user.getUsername()).setIssuedAt(new Date(now)).setExpiration(new Date(now+expiration)).signWith(key,SignatureAlgorithm.HS256).compact();
    }
}
