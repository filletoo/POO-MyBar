package br.com.mybar.project.services;

import java.util.List;

import org.springframework.stereotype.Service;

import br.com.mybar.project.models.Configuracao;
import br.com.mybar.project.repositorys.DAOConfiguracao;

@Service
public class ConfiguracaoService {
	private final DAOConfiguracao repository;
	
	public ConfiguracaoService(DAOConfiguracao repository) {
		this.repository = repository;
	}

	public List<Configuracao> getAll() {
		return repository.findAll();
	}
	
	public Configuracao criar(Configuracao configuracao) {
		return repository.save(configuracao);
	}
	
	public Configuracao editar(Configuracao configuracao) {
		return repository.save(configuracao);
	}
	
	public Boolean excluir() {
		repository.deleteAll();
		return true;
	}
}
