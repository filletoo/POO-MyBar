package br.com.mybar.project.DTOs;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PesquisaContaDto {
	
	private Integer num;
	private String cpf;
	private String nome;
	private Boolean status;
	
	public PesquisaContaDto (Integer num, String cpf, String nome,Boolean status) {
		super();
		this.num = num;
		this.cpf = cpf;
		this.nome = nome;
		this.status = status;
	}
}
