package br.com.mybar.project.repositorys;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.mybar.project.models.TipoDeItem;
import br.com.mybar.project.models.Usuario;

public interface DAOUsuario extends JpaRepository<Usuario, Integer>{
	
	List<Usuario> findByNome(String nome);
}
