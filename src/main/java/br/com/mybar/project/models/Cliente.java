package br.com.mybar.project.models;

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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "cliente")
public class Cliente {
	@Id
	@Column(name = "cpf", length = 20)
	private String cpf;
	
	//@NotBlank(message = "O nome é obrigatório")
	//@Size(min = 3, message = "O nome deve ter no mínimo 3 caracteres")
	@Column(name = "nome", columnDefinition = "TEXT", nullable = false)
	private String nome;
	
	//@NotBlank(message = "A senha é obrigatória")
	@Column(name = "celular", length = 20, nullable = false)
	private String celular;
	
	@Column(name = "sexo", length = 30, nullable = false)
	private String sexo;
	
	@OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL)
	
	//@JsonManagedReference("conta-cliente")
	@JsonIgnore
    private List<Conta> contas;
}
