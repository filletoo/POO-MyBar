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
		    AND (:nome IS NULL OR LOWER(i.conta.cliente.nome) = LOWER(%:nome%))
		    AND (:status IS NULL OR LOWER(i.status) = LOWER(:status))
		    AND (:cozinha IS NULL OR i.itemDeCardapio.tipoItem.cozinha = :cozinha)
		""")
	public List<ItemDaConta> buscar(
		    @Param("num") Integer num,
		    @Param("nome") String nome,
		    @Param("status") String status,
		    @Param("cozinha") Boolean cozinha
	);
	
	@Query("""
		    SELECT i FROM ItemDaConta i
		    WHERE (i.conta.num = :conta_num)
		    AND (i.descricao = LOWER(%:descricao%))
		""")
	public List<ItemDaConta> findByDescricaoAndContaNum(
			@Param("descricao") String descricao,
		    @Param("conta_num") Integer conta_num);
}
