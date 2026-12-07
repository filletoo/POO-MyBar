package br.com.mybar.project.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.mybar.project.DTOs.PesquisaContaDto;
import br.com.mybar.project.models.Conta;
import br.com.mybar.project.repositorys.DAOConta;

@Service
public class ContaService {

	private final DAOConta repository;
	
	public ContaService(DAOConta repository) {
		this.repository = repository;
	}

	public List<Conta> listar() {
		return repository.findAll();
	}
	
	public List<Conta> buscar(Integer num, String cpf, String nome, Boolean status) {
		return repository.buscar(num, cpf, nome, status);
	}
	
	public Optional<Conta> findById(Integer id) {
		return repository.findById(id);
	}
	
	public Conta criar(Conta conta) {
		return repository.save(conta);
	}

	public Conta editar(Conta conta) {
		return repository.save(conta);
	}

	public Boolean excluir(Integer num) {
		repository.deleteById(num);
		return true;
	}
	
	@Transactional
	public int alterarNumero(Integer numAntigo, Integer numNovo) {
		return repository.alterarNumero(numAntigo, numNovo);
	}

}
