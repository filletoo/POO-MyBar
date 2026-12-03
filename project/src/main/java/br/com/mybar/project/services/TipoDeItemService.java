package br.com.mybar.project.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.mybar.project.models.TipoDeItem;
import br.com.mybar.project.repositorys.DAOTipoDeItem;

@Service
public class TipoDeItemService {

	private final DAOTipoDeItem repository;
	
	public TipoDeItemService(DAOTipoDeItem repository) {
		this.repository = repository;
	}

	public List<TipoDeItem> buscaPorDescricao(String desc) {
		return repository.findByDescricao(desc);
	}
	
	public List<TipoDeItem> listar() {
		return repository.findAll();
	}
	
	public Optional<TipoDeItem> findById(Integer id) {
		return repository.findById(id);
	}

	public TipoDeItem criar(TipoDeItem tipoDeItem) {
		return repository.save(tipoDeItem);
	}

	public TipoDeItem editar(TipoDeItem tipoDeItem) {
		return repository.save(tipoDeItem);
	}

	public Boolean excluir(Integer id) {
		repository.deleteById(id);
		return true;
	}

}
