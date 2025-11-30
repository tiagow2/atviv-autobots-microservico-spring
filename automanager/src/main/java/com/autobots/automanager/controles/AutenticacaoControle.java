package com.autobots.automanager.controles;

import com.autobots.automanager.entidades.CredencialUsuarioSenha;
import com.autobots.automanager.entidades.Usuario;
import com.autobots.automanager.modelos.RequisicaoAutenticacao;
import com.autobots.automanager.modelos.RequisicaoRegistro;
import com.autobots.automanager.modelos.RespostaAutenticacao;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.seguranca.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/autenticacao")
public class AutenticacaoControle {

	@Autowired
	private AuthenticationManager gerenciadorAutenticacao;

	@Autowired
	private UsuarioRepositorio repositorio;

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private PasswordEncoder codificadorSenha;

	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody RequisicaoAutenticacao requisicao) {
		try {
			gerenciadorAutenticacao.authenticate(
					new UsernamePasswordAuthenticationToken(requisicao.getNomeUsuario(), requisicao.getSenha()));
		} catch (BadCredentialsException e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciais inválidas");
		}

		final String jwt = jwtUtil.gerarToken(requisicao.getNomeUsuario());
		return ResponseEntity.ok(new RespostaAutenticacao(jwt));
	}

	@PostMapping("/registro")
	public ResponseEntity<?> registro(@RequestBody RequisicaoRegistro requisicao) {
		boolean usuarioExiste = repositorio.findAll().stream()
				.anyMatch(u -> u.getCredenciais().stream()
						.anyMatch(c -> c instanceof CredencialUsuarioSenha
								&& ((CredencialUsuarioSenha) c).getNomeUsuario()
										.equals(requisicao.getNomeUsuario())));

		if (usuarioExiste) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body("Nome de usuário já existe");
		}

		Usuario usuario = new Usuario();
		usuario.setNome(requisicao.getNome());
		usuario.setNomeSocial(requisicao.getNomeSocial());
		usuario.setPerfis(requisicao.getPerfis());

		CredencialUsuarioSenha credencial = new CredencialUsuarioSenha();
		credencial.setNomeUsuario(requisicao.getNomeUsuario());
		credencial.setSenha(codificadorSenha.encode(requisicao.getSenha()));

		usuario.getCredenciais().add(credencial);
		repositorio.save(usuario);

		return ResponseEntity.status(HttpStatus.CREATED).body("Usuário registrado com sucesso");
	}
}
