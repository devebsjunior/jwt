package com.example.demo.service;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.demo.model.Users;

 

@Service
public class TokenService {
	   private static final Logger logger = LoggerFactory.getLogger(TokenService.class);

	    @Value("${jwt.secret}")
	    private String secretKey;

	    @Value("${jwt.issuer}")
	    private String issuer;

	    @Value("${jwt.expiration}")
	    private Long expiration;

	    private Algorithm algorithm;

	    @jakarta.annotation.PostConstruct
	    public void init() {
	        this.algorithm = Algorithm.HMAC256(secretKey);
	        logger.info("TokenService inicializado com sucesso");
	    }

	    public long getTempoRestanteEmMinutos(String token) {

	        try {
	            DecodedJWT jwt = JWT.require(algorithm)
	                    .withIssuer(issuer)
	                    .build()
	                    .verify(token);

	            long milliseconds =
	                    jwt.getExpiresAt().getTime() - System.currentTimeMillis();

	            return milliseconds / (1000 * 60);

	        } catch (Exception e) {
	            return 0;
	        }
	    }
	    
 
	    
	    
	    public String gerarToken(Users user) {
	        try {
	            String token = JWT.create()
	                    .withIssuer(issuer)
	                    .withSubject(user.getEmail())
	                    .withClaim("email", user.getEmail())
	                    .withClaim("perfil", user.getPerfil())
	                    .withExpiresAt(new Date(System.currentTimeMillis() + expiration))
	                    .sign(algorithm);

	        
	            return token;
	        } catch (JWTCreationException exception) {
	            logger.error("Erro ao gerar token JWT para conta: {}",
	                    user.getEmail(), exception);
	            throw new RuntimeException("Erro ao gerar token JWT", exception);
	        }
	    }
 
	    public String validarToken(String token) {
	        try {
	            String subject = JWT.require(algorithm)
	                    .withIssuer(issuer)
	                    .build()
	                    .verify(token)
	                    .getSubject();

	            logger.debug("Token validado com sucesso para conta: {}", subject);
	            return subject;
	        } catch (JWTVerificationException exception) {
	            logger.warn("Falha na validação do token JWT", exception);
	            return "";
	        } catch (Exception e) {
	            logger.error("Erro inesperado ao validar token JWT", e);
	            return "";
	        }
	    }
	    
	    
	    public String gerarTokens(Users user) {
	        return JWT.create()
	                .withIssuer(issuer)
	                .withSubject(user.getEmail())
	                .withClaim("email", user.getEmail())
	                .withClaim("username", user.getUsername())
	                .withClaim("perfil", user.getPerfil())
	                .withIssuedAt(new Date())
	                .withExpiresAt(new Date(System.currentTimeMillis() + expiration))
	                .sign(algorithm);
	    }
	    
	    public String getEmailToken(String token) {
	        try {
	            DecodedJWT jwt = JWT.require(algorithm)
	                    .withIssuer(issuer)
	                    .build()
	                    .verify(token);

	            return jwt.getClaim("email").asString();

	        } catch (Exception e) {
	            logger.error("Erro ao obter email do token", e);
	            return null;
	        }
	    }
	    
	    public String getNomeToken(String token) {
	        try {
	            DecodedJWT jwt = JWT.require(algorithm)
	                    .withIssuer(issuer)
	                    .build()
	                    .verify(token);

	            return jwt.getClaim("username").asString();

	        } catch (Exception e) {
	            logger.error("Erro ao obter username do token", e);
	            return null;
	        }
	    }
	    
	    
	    public boolean validarPorEmail(String token, String email) {
	        try {
	            DecodedJWT jwt = JWT.require(algorithm)
	                    .withIssuer(issuer)
	                    .build()
	                    .verify(token);

	            return email.equals(jwt.getClaim("email").asString());

	        } catch (Exception e) {
	            return false;
	        }
	    }
	    
	    
	  
	 
	    public boolean validarPorNomeEmail(
	            String token,
	            String username,
	            String email) {

	        try {
	            DecodedJWT jwt = JWT.require(algorithm)
	                    .withIssuer(issuer)
	                    .build()
	                    .verify(token);

	            return username.equals(jwt.getClaim("nome").asString())
	                    && email.equals(jwt.getClaim("email").asString());

	        } catch (Exception e) {
	            return false;
	        }
	    }
	    
	    public boolean tokenValido(String token) {
	        try {
	            JWT.require(algorithm)
	                    .withIssuer(issuer)
	                    .build()
	                    .verify(token);

	            return true;

	        } catch (Exception e) {
	            return false;
	        }
	    }
	    
	    public boolean validoPorMaisXMinutos(String token, long minutos) {

	        try {
	            DecodedJWT jwt = JWT.require(algorithm)
	                    .withIssuer(issuer)
	                    .build()
	                    .verify(token);

	            Date expirationDate = jwt.getExpiresAt();

	            long diferenca =
	                    expirationDate.getTime() - System.currentTimeMillis();

	            return diferenca > (minutos * 60 * 1000);

	        } catch (Exception e) {
	            return false;
	        }
	    }
	    
	    public boolean autorizado(
	            String token,
	            String email,
	            String perfil) {

	        try {
	            DecodedJWT jwt = JWT.require(algorithm)
	                    .withIssuer(issuer)
	                    .build()
	                    .verify(token);

	            String emailToken = jwt.getClaim("email").asString();
	            String perfilToken = jwt.getClaim("perfil").asString();

	            return email.equals(emailToken)
	                    && perfil.equals(perfilToken);

	        } catch (Exception e) {
	            return false;
	        }
	    }
 
	    
	     public boolean validarAcessoCompleto(
	                String token,
	                Users usuario) {

	            return tokenValido(token)
	                    && validarPorEmail(
	                            token,
	                            usuario.getEmail())
	                    && validarPorNomeEmail(
	                            token,
	                            usuario.getUsername(),
	                            usuario.getEmail());
	        }

	   
	   
}
