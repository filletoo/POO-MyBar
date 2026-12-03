package br.com.mybar.project.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.ItemDeCardapio;
import br.com.mybar.project.repositorys.DAOItemDeCardapio;

@Service
public class ItemDeCardapioService {

	private final DAOItemDeCardapio repository;
	
	public ItemDeCardapioService(DAOItemDeCardapio repository) {
		this.repository = repository;
	}

	public List<ItemDeCardapio> listar() {
		return repository.findAll();
	}
	
	public List<ItemDeCardapio> buscar(Integer cod, String descricao, Integer tipo_cod) {
		return repository.buscar(cod, descricao, tipo_cod);
	}
	
	public Optional<ItemDeCardapio> findById(Integer id) {
		return repository.findById(id);
	}
	
	public ItemDeCardapio criar(ItemDeCardapio itemDeCardapio) {
		return repository.save(itemDeCardapio);
	}

	public ItemDeCardapio editar(ItemDeCardapio itemDeCardapio) {
		return repository.save(itemDeCardapio);
	}

	public Boolean excluir(Integer id) {
		repository.deleteById(id);
		return true;
	}

}
