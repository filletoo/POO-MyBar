package br.com.mybar.project.models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Entity
@Table(name = "conta")
public class Conta {
	@Id
	@Column(name = "num")
	private Integer num;
	
	@Column(name = "status", nullable = false)
	private Boolean status = true;
	
	
	@Column(name = "data_abertura", nullable = false)
	private LocalDate data_abertura;
	
	//@NotBlank(message = "A senha é obrigatória")
	@Column(name = "hora_abertura", nullable = false)
	private LocalTime hora_abertura;
	
	@OneToMany(mappedBy = "conta", cascade = CascadeType.ALL)
	@JsonManagedReference("conta-pagamentos")
    private List<FormaPagamento> formasPagamento;
	
	@OneToMany(mappedBy = "conta", cascade = CascadeType.ALL)
	@JsonIgnore
    private List<ItemDaConta> itens;
	
	@ManyToOne
	@JoinColumn(name = "cliente_cpf")
	//@JsonBackReference("conta-cliente")
	private Cliente cliente;
	
	@ManyToOne
	@JoinColumn(name = "quem_abriu")
	//@JsonBackReference("conta-cliente")
	private Usuario quemAbriu;
	
}
