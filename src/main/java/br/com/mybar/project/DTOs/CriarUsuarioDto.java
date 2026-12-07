package br.com.mybar.project.DTOs;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CriarUsuarioDto {
	private Integer cod;
	private String nome;
	private String tipo;
	private String email;
	private Integer senha;
	
	public CriarUsuarioDto(Integer cod, String nome, String tipo, String email, Integer senha) {
		super();
		this.cod = cod;
		this.nome = nome;
		this.tipo = tipo;
		this.email = email;
		this.senha = senha;
	}
}
