package com.autobots.automanager.seguranca;

import com.autobots.automanager.entidades.CredencialUsuarioSenha;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.enumeracoes.PerfilUsuario;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class UsuarioDetalhesServico implements UserDetailsService {

	@Autowired
	private UsuarioRepositorio repositorio;

	@Override
	public UserDetails loadUserByUsername(String nomeUsuario) throws UsernameNotFoundException {
		Usuario usuario = repositorio.findAll().stream()
				.filter(u -> u.getCredenciais().stream()
						.anyMatch(c -> c instanceof CredencialUsuarioSenha
								&& ((CredencialUsuarioSenha) c).getNomeUsuario().equals(nomeUsuario)))
				.findFirst()
				.orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + nomeUsuario));

		CredencialUsuarioSenha credencial = usuario.getCredenciais().stream()
				.filter(c -> c instanceof CredencialUsuarioSenha
						&& ((CredencialUsuarioSenha) c).getNomeUsuario().equals(nomeUsuario))
				.map(c -> (CredencialUsuarioSenha) c)
				.findFirst()
				.orElseThrow(() -> new UsernameNotFoundException("Credencial não encontrada"));

		List<GrantedAuthority> autoridades = new ArrayList<>();
		Set<PerfilUsuario> perfis = usuario.getPerfis();
		for (PerfilUsuario perfil : perfis) {
			autoridades.add(new SimpleGrantedAuthority("ROLE_" + perfil.name()));
		}

		return new User(credencial.getNomeUsuario(), credencial.getSenha(), autoridades);
	}
}
