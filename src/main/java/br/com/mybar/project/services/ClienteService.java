package br.com.mybar.project.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.mybar.project.models.Cliente;
import br.com.mybar.project.repositorys.DAOCliente;

@Service
public class ClienteService {

	private final DAOCliente repository;
	
	public ClienteService(DAOCliente repository) {
		this.repository = repository;
	}

	public List<Cliente> listar() {
		return repository.findAll();
	}
	
	public Optional<Cliente> findByCpf(String cpf) {
		return repository.findById(cpf);
	}
	
	public Cliente criar(Cliente cliente) {
		return repository.save(cliente);
	}

	public Cliente editar(Cliente cliente) {
		return repository.save(cliente);
	}

	public Boolean excluir(String cpf) {
		repository.deleteById(cpf);
		return true;
	}

}
