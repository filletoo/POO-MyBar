package br.com.mybar.project.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.Email;
//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Entity
@Table(name = "usuario")
public class Usuario {
	@Id
	@Column(name = "cod")
	private Integer cod;
	
	@NotBlank(message = "O nome é obrigatório")
	@Column(name = "nome", length = 200, nullable = false)
	private String nome;
	
	@Email(message = "Insira um email válido")
	@NotBlank(message = "O email é obrigatório")
	@Column(name = "email", length = 50, nullable = false)
	private String email;
	
	@NotBlank(message = "A senha é obrigatória")
	@Column(name = "senha", columnDefinition = "TEXT", nullable = false)
	private String senha;
	
	@NotBlank(message = "O tipo é obrigatório")
	@Column(name = "tipo", columnDefinition = "TEXT", nullable = false)
	private String tipo;
	
	public Boolean checkSenha(String senha) {
		return senha.equals(this.senha);
	}
	
	public Boolean checkUsuario(Usuario usuario) {
		//checka se é o tipo de usuario desejado
		if (!(this.getTipo().equalsIgnoreCase(usuario.getTipo()))) return false;
		
		//checka a senha
		return this.checkSenha(usuario.getSenha());
		
	}
	
	@OneToMany(mappedBy = "garcomLancou")
	@JsonIgnore
    private List<ItemDaConta> garcomItensLancados;
	
	@OneToMany(mappedBy = "quemLancou")
	@JsonIgnore
    private List<FormaPagamento> garcomPagamentosLancados;
	
	@OneToMany(mappedBy = "garcomEntregou")
	@JsonIgnore
    private List<ItemDaConta> garcomItensEntregues;
	
	@OneToMany(mappedBy = "atendenteEntregou")
	@JsonIgnore
    private List<ItemDaConta> atendenteItensEntregues;
	
	@OneToMany(mappedBy = "quemAbriu")
	@JsonIgnore
    private List<Conta> contasAbertas;
}
