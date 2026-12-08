package br.com.mybar.project.services;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.stereotype.Service;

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
	
	public boolean checarUsuario(Integer cod, String senha, String tipo) {
		Usuario usuario = repository.findById(cod).orElseThrow(() -> new NoSuchElementException("Usuario não encontrado."));
		
		if (senha != null) {
			if (!senha.equals(usuario.getSenha())) {
				throw new IllegalArgumentException("A senha está incorreta.");
			}
		}
		
		if (!tipo.equalsIgnoreCase(usuario.getTipo())) 
			throw new IllegalArgumentException("O usuário informado não possui perfil de " + tipo);
		
		return true;
	}
	
	public boolean checarUsuario(Usuario usuario, String senha, String tipo) {
		if (senha != null) {
			if (!senha.equals(usuario.getSenha())) {
				throw new IllegalArgumentException("A senha está incorreta.");
			}
		}
		
		if (!tipo.equalsIgnoreCase(usuario.getTipo())) 
			throw new IllegalArgumentException("O usuário informado não possui perfil de " + tipo);
		
		return true;
	}
	
	public boolean validarSenha(String senha, String tipo) {
		boolean temLetra = false, temNumero = false, temSimbolo = false, temEspaco = false;
		
		if (senha == null || senha.isEmpty()) {
            return false;
        }

        for (int i = 0; i < senha.length(); i++) {
            char c = senha.charAt(i);

            if (Character.isLetter(c)) {
                temLetra = true;
            } else if (Character.isDigit(c)) {
                temNumero = true;
            } else if (!Character.isWhitespace(c)) {
                temSimbolo = true;
            }else if (Character.isWhitespace(c)) {
                temEspaco = true;
            }

        }
        
		if ("ADMINISTRADOR".equalsIgnoreCase(tipo)) {
			if (senha.length() < 8) return false;
			System.out.println("oi");
			return temLetra && temNumero && temSimbolo;

		}else {
			if (senha.length() != 4) return false;
			
			return temNumero && !temLetra && !temSimbolo && !temEspaco;
		}
	}
	

}
