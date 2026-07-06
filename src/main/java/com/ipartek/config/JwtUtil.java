package com.ipartek.config;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {					
	
	private final String SECRET_KEY = "1234567890qwertyuiopasdfghjklzxcvbnm1234567890qwertyuiopasdfghjklzxcvbnm";
	private final long EXPIRATION_TIME = 1000 * 60 * 60 * 24; 
	private SecretKey key;

	public JwtUtil() {
		this.key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
	}

	public String generateToken(String username, String rol) {
		Date now = new Date();
		Date expiryDate = new Date(now.getTime() + EXPIRATION_TIME);
		
		return Jwts.builder()
		        .subject(username)
		        .claim("rol", rol)
		        .issuedAt(now)
		        .expiration(expiryDate)
		        .signWith(key)
		        .compact();
	}

	public Claims extractClaims(String token) {
	    return Jwts.parser()
	            .verifyWith(key)
	            .build()
	            .parseSignedClaims(token)
	            .getPayload();
	}
	 	
	public boolean isTokenValid(String token) {
	    try {
	        Claims claims = extractClaims(token);
	        return claims.getExpiration().after(new Date());
	    } catch (JwtException | IllegalArgumentException e) {
	        return false;
	    }
	}
}