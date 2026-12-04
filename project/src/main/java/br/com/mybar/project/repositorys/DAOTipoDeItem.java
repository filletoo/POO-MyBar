package br.com.mybar.project.repositorys;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.mybar.project.models.Conta;
import br.com.mybar.project.models.TipoDeItem;

public interface DAOTipoDeItem extends JpaRepository<TipoDeItem, Integer>{
	
	@Query("""
		    SELECT c FROM TipoDeItem c
		    WHERE (:descricao IS NULL OR LOWER(c.descricao) LIKE LOWER(CONCAT('%', :descricao, '%')))
		""")
	public List<TipoDeItem> buscar(
		    @Param("descricao") String descricao
	);
	
	List<TipoDeItem> findByDescricao(String desc);

}
