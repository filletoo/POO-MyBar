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
	Integer codigoItem;
	Integer quant;
	Usuario garcom;
	
	public ItemDaContaDto(Integer codigoItem, 
			Integer quant, Usuario garcom) {
		super();
		this.codigoItem = codigoItem;
		this.quant = quant;
		this.garcom = garcom;
	}
}
