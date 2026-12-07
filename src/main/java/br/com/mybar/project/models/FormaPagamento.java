package br.com.mybar.project.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "forma_pagamento")
public class FormaPagamento {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Integer id;
	
	//@NotBlank(message = "O nome é obrigatório")
	//@Size(min = 3, message = "O nome deve ter no mínimo 3 caracteres")
	@Column(name = "forma", length = 45, nullable = false)
	private String forma;
	
	//@Email(message = "Insira um email válido")
	//@NotBlank(message = "O email é obrigatório")
	@Column(name = "valor", nullable = false)
	private float valor;
	
	//@NotBlank(message = "A senha é obrigatória")
	@Column(name = "ativo", nullable = false)
	private Boolean ativo = true;
	
	@ManyToOne
	@JoinColumn(name = "conta_num")
	@JsonBackReference("conta-pagamentos")
	private Conta conta;
	
	@ManyToOne
	@JoinColumn(name = "quem_lancou")
	private Usuario quemLancou;
}
