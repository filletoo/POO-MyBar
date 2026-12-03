package br.com.mybar.project.models;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "configuracao")
public class Configuracao {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Integer id;
	
	//@NotBlank(message = "O nome é obrigatório")
	//@Size(min = 3, message = "O nome deve ter no mínimo 3 caracteres")
	@Column(name = "valor_ingresso_masc", nullable = false)
	private float valor_ingresso_masc;
	
	//@Email(message = "Insira um email válido")
	//@NotBlank(message = "O email é obrigatório")
	@Column(name = "valor_ingresso_fem", nullable = false)
	private float valor_ingresso_fem;
	
	//@NotBlank(message = "A senha é obrigatória")
	@Column(name = "modo_operacao", columnDefinition = "TEXT", nullable = false)
	private String modo_operacao;
	
	@Column(name = "data_liberar", nullable = false)
	private LocalDate data_liberar;
	
	//@NotBlank(message = "A senha é obrigatória")
	@Column(name = "hora_liberar", nullable = false)
	private LocalTime hora_liberar;
	
	@Column(name = "data_fechar", nullable = false)
	private LocalDate data_fechar;
	
	//@NotBlank(message = "A senha é obrigatória")
	@Column(name = "hora_fechar", nullable = false)
	private LocalTime hora_fechar;
}
