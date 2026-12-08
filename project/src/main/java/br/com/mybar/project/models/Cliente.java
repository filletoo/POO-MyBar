package br.com.mybar.project.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Entity
@Table(name = "cliente")
public class Cliente {
	@Id
	@Column(name = "cpf", length = 20)
	private String cpf;
	
	@NotBlank(message = "O nome é obrigatório")
	@Column(name = "nome", columnDefinition = "TEXT", nullable = false)
	private String nome;
	
	@NotBlank(message = "O celular é obrigatório")
	@Column(name = "celular", length = 20, nullable = false)
	private String celular;
	
	@NotBlank(message = "O sexo é obrigatório")
	@Column(name = "sexo", length = 30, nullable = false)
	private String sexo;
	
	@OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL)
	@JsonIgnore
    private List<Conta> contas;
}
