package com.autobots.automanager.modelos;

import com.autobots.automanager.enumeracoes.PerfilUsuario;
import lombok.Data;

import java.util.Set;

@Data
public class RequisicaoRegistro {
	private String nome;
	private String nomeSocial;
	private Set<PerfilUsuario> perfis;
	private String nomeUsuario;
	private String senha;
}
