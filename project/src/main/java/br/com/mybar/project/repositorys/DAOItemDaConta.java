package br.com.mybar.project.repositorys;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.mybar.project.models.ItemDaConta;

public interface DAOItemDaConta extends JpaRepository<ItemDaConta, Integer>{
	@Query("""
		    SELECT i FROM ItemDaConta i
		    WHERE (:num IS NULL OR i.conta.num = :num)
		    AND (:nome IS NULL OR i.conta.cliente.nome = :nome)
		    AND (:status IS NULL OR i.status = :status)
		""")
	List<ItemDaConta> buscar(
		    @Param("num") Integer num,
		    @Param("nome") String nome,
		    @Param("status") String status
	);
}
