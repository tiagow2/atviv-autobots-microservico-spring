package com.autobots.automanager.seguranca;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class JwtFiltroRequisicao extends OncePerRequestFilter {

	@Autowired
	private UsuarioDetalhesServico usuarioDetalhesServico;

	@Autowired
	private JwtUtil jwtUtil;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {

		final String cabecalhoAutorizacao = request.getHeader("Authorization");

		String nomeUsuario = null;
		String jwt = null;

		if (cabecalhoAutorizacao != null && cabecalhoAutorizacao.startsWith("Bearer ")) {
			jwt = cabecalhoAutorizacao.substring(7);
			try {
				nomeUsuario = jwtUtil.extrairNomeUsuario(jwt);
			} catch (Exception e) {
				logger.error("Erro ao extrair token JWT", e);
			}
		}

		if (nomeUsuario != null && SecurityContextHolder.getContext().getAuthentication() == null) {
			UserDetails detalhesUsuario = this.usuarioDetalhesServico.loadUserByUsername(nomeUsuario);

			if (jwtUtil.validarToken(jwt, detalhesUsuario.getUsername())) {
				UsernamePasswordAuthenticationToken tokenAutenticacao = new UsernamePasswordAuthenticationToken(
						detalhesUsuario, null, detalhesUsuario.getAuthorities());
				tokenAutenticacao.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
				SecurityContextHolder.getContext().setAuthentication(tokenAutenticacao);
			}
		}
		chain.doFilter(request, response);
	}
}
