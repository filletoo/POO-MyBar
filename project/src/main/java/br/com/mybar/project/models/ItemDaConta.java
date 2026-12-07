package br.com.mybar.project.models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "item_da_conta")
public class ItemDaConta {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Integer id;
	
	//@NotBlank(message = "O nome é obrigatório")
	//@Size(min = 3, message = "O nome deve ter no mínimo 3 caracteres")
	@Column(name = "status")
	private String status;
	
	@Column(name = "quant", nullable = false)
	private Integer quant;
	
	@Column(name = "descricao", nullable = false)
	private String descricao;
	
	@Column(name = "valor", nullable = false)
	private Float valor;
	
	//@Email(message = "Insira um email válido")
	//@NotBlank(message = "O email é obrigatório")
	@Column(name = "data_solicitacao")
	private LocalDate data_solicitacao;
	
	//@NotBlank(message = "A senha é obrigatória")
	@Column(name = "hora_solicitacao")
	private LocalTime hora_solicitacao;
	
	@Column(name = "data_receb_cozinha")
	private LocalDate data_receb_cozinha;
	
	//@NotBlank(message = "A senha é obrigatória")
	@Column(name = "hora_receb_cozinha")
	private LocalTime hora_receb_cozinha;
	
	@Column(name = "data_entrega_cozinha")
	private LocalDate data_entrega_cozinha;
	
	//@NotBlank(message = "A senha é obrigatória")
	@Column(name = "hora_entrega_cozinha")
	private LocalTime hora_entrega_cozinha;
	
	@Column(name = "data_receb_bar")
	private LocalDate data_receb_bar;
	
	//@NotBlank(message = "A senha é obrigatória")
	@Column(name = "hora_receb_bar")
	private LocalTime hora_receb_bar;
	
	@Column(name = "data_entrega_bar")
	private LocalDate data_entrega_bar;
	
	//@NotBlank(message = "A senha é obrigatória")
	@Column(name = "hora_entrega_bar")
	private LocalTime hora_entrega_bar;
	
	@Column(name = "ativo")
	private Boolean ativo = true;
	
	@ManyToOne
	@JoinColumn(name = "conta_num")
	//@JsonBackReference("conta-itens")
	private Conta conta;
	
	@ManyToOne
	@JoinColumn(name = "quem_lancou_cod")
	private Usuario garcomLancou;
	
	@ManyToOne
	@JoinColumn(name = "garcom_cod")
	//@JsonBackReference("conta-itens")
	private Usuario garcomEntregou;
	
	@ManyToOne
	@JoinColumn(name = "atendente_cod")
	//@JsonBackReference("conta-itens")
	private Usuario atendenteEntregou;
	
	@ManyToOne
	@JoinColumn(name = "item_de_cardapio_cod")
	//@JsonBackReference("item-cardapio")
	private ItemDeCardapio itemDeCardapio;
	
}
