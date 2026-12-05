package br.com.mybar.project.models;

import java.util.List;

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

@Data
@Entity
@Table(name = "tipo_de_item")
public class TipoDeItem {
	@Id
	@Column(name = "cod")
	private Integer cod;
	
	//@NotBlank(message = "O nome é obrigatório")
	//@Size(min = 3, message = "O nome deve ter no mínimo 3 caracteres")
	@Column(name = "descricao", columnDefinition = "TEXT", nullable = false)
	private String descricao;
	
	//@Email(message = "Insira um email válido")
	//@NotBlank(message = "O email é obrigatório")
	@Column(name = "gorjeta", nullable = false)
	private float gorjeta;
	
	@Column(name = "cozinha", nullable = false)
	private Boolean cozinha;
	
	@Column(name = "ativo", nullable = false)
	private Boolean ativo = true;
	
	@OneToMany(mappedBy = "tipoItem", cascade = CascadeType.ALL)
	//@JsonManagedReference("cardapio-tipo")
	@JsonIgnore
    private List<ItemDeCardapio> itensDeCardapio;
}
