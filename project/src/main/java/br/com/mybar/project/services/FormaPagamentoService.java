package br.com.mybar.project.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.mybar.project.models.FormaPagamento;
import br.com.mybar.project.repositorys.DAOFormaPagamento;

@Service
public class FormaPagamentoService {

	private final DAOFormaPagamento repository;
	
	public FormaPagamentoService(DAOFormaPagamento repository) {
		this.repository = repository;
	}

	public List<FormaPagamento> listar() {
		return repository.findAll();
	}
	
	public FormaPagamento criar(FormaPagamento formaPagamento) {
		return repository.save(formaPagamento);
	}

	public FormaPagamento editar(FormaPagamento formaPagamento) {
		return repository.save(formaPagamento);
	}

	public Boolean excluir(Integer id) {
		repository.deleteById(id);
		return true;
	}

	public Optional<FormaPagamento> findById(Integer id) {
		return repository.findById(id);
	}

}
