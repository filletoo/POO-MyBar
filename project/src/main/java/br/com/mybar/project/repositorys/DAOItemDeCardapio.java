package br.com.mybar.project.repositorys;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.mybar.project.models.ItemDeCardapio;

public interface DAOItemDeCardapio extends JpaRepository<ItemDeCardapio, Integer>{
	
	@Query("""
		    SELECT c FROM ItemDeCardapio c
		    WHERE (:cod IS NULL OR c.cod = :cod)
		    AND (:descricao IS NULL OR LOWER(c.descricao) LIKE LOWER(CONCAT('%', :descricao, '%')))
		    AND (:tipo_cod IS NULL OR c.tipoItem.cod = :tipo_cod)
		""")
	public List<ItemDeCardapio> buscar(
		    @Param("cod") Integer cod,
		    @Param("descricao") String descricao,
		    @Param("tipo_cod") Integer tipo_cod
	);
}
