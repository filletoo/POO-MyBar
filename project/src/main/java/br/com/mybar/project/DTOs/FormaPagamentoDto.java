package br.com.mybar.project.DTOs;

import br.com.mybar.project.models.Usuario;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FormaPagamentoDto {
	private Float valor;
	private String forma;
	private Usuario garcom;
	
	public FormaPagamentoDto(Float valor, String forma, Usuario garcom) {
		super();
		this.valor = valor;
		this.forma = forma;
		this.garcom = garcom;
	}
}
