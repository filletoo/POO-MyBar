package br.com.mybar.project.DTOs;

import java.time.LocalDate;
import java.time.LocalTime;

import br.com.mybar.project.models.Cliente;
import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.Usuario;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContaDto {
	Cliente cliente;
	Conta conta;
	Usuario garcom;
	
	public ContaDto(Cliente cliente, Conta conta, Usuario garcom) {
		super();
		this.cliente = cliente;
		this.conta = conta;
		this.garcom = garcom;
	}
}
