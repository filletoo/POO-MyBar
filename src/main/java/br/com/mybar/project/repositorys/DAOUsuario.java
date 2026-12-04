package br.com.mybar.project.repositorys;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.TipoDeItem;
import br.com.mybar.project.models.Usuario;

public interface DAOUsuario extends JpaRepository<Usuario, Integer>{
	
	List<Usuario> findByNome(String nome);
	
	@Query("""
		    SELECT c FROM Usuario c
		    WHERE (:cod IS NULL OR c.cod = :cod)
		    AND (:nome IS NULL OR LOWER(c.nome) LIKE LOWER(CONCAT('%', :nome, '%')))
		""")
	public List<Usuario> buscar(
		    @Param("cod") Integer cod,
		    @Param("nome") String nome
	);
	
}
