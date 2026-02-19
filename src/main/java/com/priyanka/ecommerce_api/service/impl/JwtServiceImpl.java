package com.priyanka.ecommerce_api.service.impl;

import com.priyanka.ecommerce_api.exception.JwtValidationException;
import com.priyanka.ecommerce_api.service.inf.IJwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtServiceImpl implements IJwtService {

    private final String secretKey = "ThisIsMySuperLongSecretKeyWhichIsEnoughForSHA12345678910";


    @Override
    public String generateToken(String email){
        Map<String,Object> claims = new HashMap<>();
        claims.put("email",email);
        return Jwts.builder()
                .claims(claims)
                .subject(email)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis()+1000*60*50))
                .signWith(getKey())
                .compact();
    }

    @Override
    public SecretKey getKey(){
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    @Override
    public boolean validateToken(String token, UserDetails userDetails) {
        final String email = extractUserEmail(token);
        return (email.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    private <T> T extractClaims(String token, Function<Claims,T> claimResolver){
        try{
            final Claims claim = extractAllClaims(token);
            return claimResolver.apply(claim);
        }
        catch(Exception e){
            throw new JwtValidationException("Jwt Validation Exception");
        }

    }

    private Claims extractAllClaims(String token){
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUserEmail(String token){
        return extractClaims(token,Claims::getSubject);
    }

    public boolean isTokenExpired(String token){
        return extractClaims(token,Claims::getExpiration).before((new Date()));
    }

//    @Override
//    public String generateSecretKey(){
//        try{
//            KeyGenerator keyGenerator = KeyGenerator.getInstance("HmacSHA256");
//            SecretKey secretKey = keyGenerator.generateKey();
//            return Base64.getEncoder().encodeToString(secretKey.getEncoded());
//        }
//        catch(NoSuchAlgorithmException ex){
//            throw new RuntimeException("Error generating secret key");
//        }
//    }
}
