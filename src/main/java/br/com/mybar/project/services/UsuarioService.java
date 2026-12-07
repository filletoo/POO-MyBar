package br.com.mybar.project.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.Usuario;
import br.com.mybar.project.repositorys.DAOUsuario;

@Service
public class UsuarioService {

	private final DAOUsuario repository;
	
	public UsuarioService(DAOUsuario repository) {
		this.repository = repository;
	}

	public List<Usuario> listar() {
		return repository.findAll();
	}

	public Usuario criar(Usuario usuario) {
		return repository.save(usuario);
	}

	public Usuario editar(Usuario usuario) {
		return repository.save(usuario);
	}

	public Boolean excluir(Integer cod) {
		repository.deleteById(cod);
		return true;
	}
	
	public Optional<Usuario> findByCod(Integer cod) {
		return repository.findById(cod);
	}
	
	public List<Usuario> buscaPorNome(String nome) {
		return repository.findByNome(nome);
	}

	public List<Usuario> buscar(Integer cod, String nome) {
		return repository.buscar(cod, nome);
	}

}
