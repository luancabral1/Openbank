package open.bank.api.repository;

import open.bank.api.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TransacaoRepository extends JpaRepository<Transacao, Integer> {

    @Query("""
            select t
            from Transacao t
            where (
                (t.contaOrigem is not null and t.contaOrigem.id = :contaId)
                or (t.contaDestino is not null and t.contaDestino.id = :contaId)
            )
              and (:inicio is null or t.dataTransacao >= :inicio)
              and (:fim is null or t.dataTransacao <= :fim)
            order by t.dataTransacao desc
            """)
    List<Transacao> buscarHistoricoDaConta(
            @Param("contaId") Integer contaId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim
    );

    @Modifying
    @Query("""
            delete from Transacao t
            where (t.contaOrigem is not null and t.contaOrigem.id = :contaId)
               or (t.contaDestino is not null and t.contaDestino.id = :contaId)
            """)
    void deleteByContaId(@Param("contaId") Integer contaId);
}
