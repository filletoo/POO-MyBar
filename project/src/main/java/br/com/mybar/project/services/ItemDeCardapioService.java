package br.com.mybar.project.services;

import java.util.List;

import org.springframework.stereotype.Service;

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
