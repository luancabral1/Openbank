package open.bank.api.repository;

import open.bank.api.model.Relatorio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RelatorioRepository extends JpaRepository<Relatorio, Integer> {

    List<Relatorio> findAllByOrderByDataGeracaoDesc();
}
