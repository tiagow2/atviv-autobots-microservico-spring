package com.autobots.automanager.seguranca;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {

	private final Key chaveSecreta = Keys.secretKeyFor(SignatureAlgorithm.HS256);
	private final long validadeToken = 1000 * 60 * 60 * 10;

	public String extrairNomeUsuario(String token) {
		return extrairClaim(token, Claims::getSubject);
	}

	public Date extrairDataExpiracao(String token) {
		return extrairClaim(token, Claims::getExpiration);
	}

	public <T> T extrairClaim(String token, Function<Claims, T> resolvedor) {
		final Claims claims = extrairTodasClaims(token);
		return resolvedor.apply(claims);
	}

	private Claims extrairTodasClaims(String token) {
		return Jwts.parserBuilder()
				.setSigningKey(chaveSecreta)
				.build()
				.parseClaimsJws(token)
				.getBody();
	}

	private Boolean tokenExpirado(String token) {
		return extrairDataExpiracao(token).before(new Date());
	}

	public String gerarToken(String nomeUsuario) {
		Map<String, Object> claims = new HashMap<>();
		return criarToken(claims, nomeUsuario);
	}

	private String criarToken(Map<String, Object> claims, String assunto) {
		return Jwts.builder()
				.setClaims(claims)
				.setSubject(assunto)
				.setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis() + validadeToken))
				.signWith(chaveSecreta, SignatureAlgorithm.HS256)
				.compact();
	}

	public Boolean validarToken(String token, String nomeUsuario) {
		final String usuarioExtraido = extrairNomeUsuario(token);
		return (usuarioExtraido.equals(nomeUsuario) && !tokenExpirado(token));
	}
}
