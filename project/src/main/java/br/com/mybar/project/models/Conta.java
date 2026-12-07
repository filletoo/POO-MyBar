package br.com.mybar.project.models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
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
import lombok.ToString;

@Data
@Entity
@Table(name = "conta")
public class Conta {
	@Id
	@Column(name = "num")
	private Integer num;
	
	//@NotBlank(message = "O nome é obrigatório")
	//@Size(min = 3, message = "O nome deve ter no mínimo 3 caracteres")
	@Column(name = "status", nullable = false)
	private Boolean status = true;
	
	//@Email(message = "Insira um email válido")
	//@NotBlank(message = "O email é obrigatório")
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
