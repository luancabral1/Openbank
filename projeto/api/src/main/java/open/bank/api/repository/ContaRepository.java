package open.bank.api.repository;

import open.bank.api.model.Conta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContaRepository extends JpaRepository<Conta, Integer> {

    boolean existsByNumeroConta(String numeroConta);

    List<Conta> findByClienteId(Integer clienteId);

    boolean existsByClienteId(Integer clienteId);
}
