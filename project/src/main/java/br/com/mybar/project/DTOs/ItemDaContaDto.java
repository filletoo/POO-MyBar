package br.com.mybar.project.DTOs;

import java.time.LocalDate;
import java.time.LocalTime;

import br.com.mybar.project.models.Cliente;
import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.ItemDaConta;
import br.com.mybar.project.models.Usuario;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemDaContaDto {
	Cliente cliente;
	Conta conta;
	ItemDaConta itemDaConta;
	Integer cod_cardapio;
	Usuario garcom;
	
	public ItemDaContaDto(Cliente cliente, Conta conta, Integer cod_cardapio, 
			Integer quant, Usuario garcom, ItemDaConta itemDaConta) {
		super();
		this.cliente = cliente;
		this.conta = conta;
		this.cod_cardapio = cod_cardapio;
		this.garcom = garcom;
		this.itemDaConta = itemDaConta;
	}
}
