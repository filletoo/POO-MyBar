package br.com.mybar.project.DTOs;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GetUsuarioDto {
	private String nome;
	
	public GetUsuarioDto(String nome) {
		super();
		this.nome = nome;
	}
}
