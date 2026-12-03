package br.com.mybar.project.DTOs;

import br.com.mybar.project.models.ItemDeCardapio;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ItemDeCardapioDto {
	ItemDeCardapio itemDeCardapio;
	Integer cod_tipoDeItem;
	
	public ItemDeCardapioDto(ItemDeCardapio itemDeCardapio, Integer cod_tipoDeItem) {
		super();
		this.itemDeCardapio = itemDeCardapio;
		this.cod_tipoDeItem = cod_tipoDeItem;
	}
}
