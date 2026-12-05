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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "item_de_cardapio")
public class ItemDeCardapio {
	@Id
	@Column(name = "cod")
	private Integer cod;
	
	//@NotBlank(message = "O nome é obrigatório")
	//@Size(min = 3, message = "O nome deve ter no mínimo 3 caracteres")
	@Column(name = "descricao", columnDefinition = "TEXT", nullable = false)
	private String descricao;
	
	//@Email(message = "Insira um email válido")
	//@NotBlank(message = "O email é obrigatório")
	@Column(name = "valor", nullable = false)
	private float valor;
	
	@Column(name = "ativo", nullable = false)
	private Boolean ativo = true;
	
	@ManyToOne
	@JoinColumn(name = "tipo_de_item_cod")
	//@JsonBackReference("cardapio-tipo")
	private TipoDeItem tipoItem;
	
	@OneToMany(mappedBy = "itemDeCardapio", cascade = CascadeType.ALL)
	//@JsonManagedReference("item-cardapio")
	@JsonIgnore
    private List<ItemDaConta> itensDaConta;
	
}
