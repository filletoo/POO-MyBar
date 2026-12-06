package br.com.mybar.project.repositorys;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.mybar.project.models.Conta;

public interface DAOConta extends JpaRepository<Conta, Integer>{
	
	@Query("""
		    SELECT c FROM Conta c
		    WHERE (:num IS NULL OR c.num = :num)
		    AND (:cpf IS NULL OR c.cliente.cpf = :cpf)
		    AND (:nome IS NULL OR LOWER(c.cliente.nome) LIKE LOWER(CONCAT('%', :nome, '%')))
		    AND (:status IS NULL OR c.status = :status)
		""")
	public List<Conta> buscar(
		    @Param("num") Integer num,
		    @Param("cpf") String cpf,
		    @Param("nome") String nome,
		    @Param("status") Boolean status
	);
	
	@Modifying
    @Query("UPDATE Conta c SET c.num = :novoNumero WHERE c.num = :numeroAntigo")
    public int alterarNumero(@Param("numeroAntigo") Integer numeroAntigo, @Param("novoNumero") Integer novoNumero);
	
}
