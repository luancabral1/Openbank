package open.bank.api.repository;

import open.bank.api.model.TipoConta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoContaRepository extends JpaRepository<TipoConta, Integer> {
}
