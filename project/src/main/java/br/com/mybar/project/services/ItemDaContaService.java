package br.com.mybar.project.services;

import java.util.List;

import org.springframework.stereotype.Service;

import br.com.mybar.project.models.ItemDaConta;
import br.com.mybar.project.repositorys.DAOItemDaConta;

@Service
public class ItemDaContaService {

	private final DAOItemDaConta repository;
	
	public ItemDaContaService(DAOItemDaConta repository) {
		this.repository = repository;
	}

	public List<ItemDaConta> buscar(Integer conta_num, String cliente_nome, String status) {
		return repository.buscar(conta_num, cliente_nome, status);
	}

	public ItemDaConta criar(ItemDaConta itemDaConta) {
		return repository.save(itemDaConta);
	}

	public ItemDaConta editar(ItemDaConta itemDaConta) {
		return repository.save(itemDaConta);
	}

	public Boolean excluir(Integer id) {
		repository.deleteById(id);
		return true;
	}

}
