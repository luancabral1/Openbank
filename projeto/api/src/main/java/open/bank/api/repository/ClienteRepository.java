package open.bank.api.repository;

import open.bank.api.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    boolean existsByEmail(String email);

    boolean existsByNif(String nif);

    boolean existsByEmailAndIdNot(String email, Integer id);

    boolean existsByNifAndIdNot(String nif, Integer id);

    Optional<Cliente> findByEmail(String email);

    List<Cliente> findByNomeContainingIgnoreCaseOrEmailContainingIgnoreCaseOrNifContainingIgnoreCase(
            String nome,
            String email,
            String nif
    );
}
