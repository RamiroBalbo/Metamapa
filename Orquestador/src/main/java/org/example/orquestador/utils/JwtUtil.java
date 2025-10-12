package org.example.orquestador.utils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;

import java.security.Key;
import java.util.Date;

public class JwtUtil {
    @Getter
    private static final Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    private static final long ACCESS_TOKEN_VALIDITY = 15*60*1000; //Ver, esto es 15 min
    private static final long REFRESH_TOKEN_VALIDITY = 7*24*60*60*1000; // 7 dias

    public static String generarAccessToken(String username){
        return Jwts.builder().
                setSubject(username).
                setIssuer("Metamapa").
                setExpiration(new Date(System.currentTimeMillis()+ACCESS_TOKEN_VALIDITY)).
                signWith(key).
                compact();
    } // se pueden guardar roles y permisos

    public static String generarRefreshToken(String username){
        return Jwts.builder().
                setSubject(username).
                setIssuer("Metamapa").
                setExpiration(new Date(System.currentTimeMillis()+REFRESH_TOKEN_VALIDITY)).
                claim("type","refresh"). // aca se pone los roles
                signWith(key). // firma el token, para luego saber si es de mi sistema
                compact();
    } // idem

    public static String validarToken(String token){
        return Jwts.
                parserBuilder().
                setSigningKey(key).
                build().
                parseClaimsJws(token).
                getBody().
                getSubject();
    }

}
