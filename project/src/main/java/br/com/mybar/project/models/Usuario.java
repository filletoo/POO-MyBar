package br.com.mybar.project.models;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import br.com.mybar.project.models.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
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
	
	//@NotBlank(message = "O nome é obrigatório")
	//@Size(min = 3, message = "O nome deve ter no mínimo 3 caracteres")
	@Column(name = "nome", length = 200, nullable = false)
	private String nome;
	
	//@Email(message = "Insira um email válido")
	//@NotBlank(message = "O email é obrigatório")
	@Column(name = "email", length = 50, nullable = false)
	private String email;
	
	//@NotBlank(message = "A senha é obrigatória")
	@Column(name = "senha", columnDefinition = "TEXT", nullable = false)
	private String senha;
	
	//@NotBlank(message = "O telefone é obrigatório")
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
	
	@OneToMany(mappedBy = "garcomLancou", cascade = CascadeType.ALL)
	@JsonIgnore
    private List<ItemDaConta> garcomItensLancados;
	
	@OneToMany(mappedBy = "quemLancou", cascade = CascadeType.ALL)
	@JsonIgnore
    private List<FormaPagamento> garcomPagamentosLancados;
	
	@OneToMany(mappedBy = "garcomEntregou", cascade = CascadeType.ALL)
	@JsonIgnore
    private List<ItemDaConta> garcomItensEntregues;
	
	@OneToMany(mappedBy = "atendenteEntregou", cascade = CascadeType.ALL)
	@JsonIgnore
    private List<ItemDaConta> atendenteItensEntregues;
	
	@OneToMany(mappedBy = "quemAbriu", cascade = CascadeType.ALL)
	@JsonIgnore
    private List<Conta> contasAbertas;
}
