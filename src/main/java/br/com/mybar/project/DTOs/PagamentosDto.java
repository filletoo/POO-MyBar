package br.com.mybar.project.DTOs;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PagamentosDto {
	float total_deve;
	float total_pagar;
	
	public PagamentosDto(float total_deve, float total_pagar) {
		super();
		this.total_deve = total_deve;
		this.total_pagar = total_pagar;
	}
}
