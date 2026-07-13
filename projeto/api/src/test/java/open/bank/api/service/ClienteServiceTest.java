package open.bank.api.service;

import open.bank.api.exception.RegraNegocioException;
import open.bank.api.model.Cliente;
import open.bank.api.repository.ClienteRepository;
import open.bank.api.repository.ContaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ClienteServiceTest {

    @Test
    void eliminarClienteSemContasRemoveRegisto() {
        ClienteRepository clienteRepository = mock(ClienteRepository.class);
        ContaRepository contaRepository = mock(ContaRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        Cliente cliente = new Cliente();

        when(clienteRepository.findById(4)).thenReturn(Optional.of(cliente));
        when(contaRepository.existsByClienteId(4)).thenReturn(false);

        ClienteService service = new ClienteService(clienteRepository, passwordEncoder, contaRepository);
        service.eliminar(4);

        verify(clienteRepository).delete(cliente);
    }

    @Test
    void eliminarClienteComContasERecusado() {
        ClienteRepository clienteRepository = mock(ClienteRepository.class);
        ContaRepository contaRepository = mock(ContaRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        Cliente cliente = new Cliente();

        when(clienteRepository.findById(4)).thenReturn(Optional.of(cliente));
        when(contaRepository.existsByClienteId(4)).thenReturn(true);

        ClienteService service = new ClienteService(clienteRepository, passwordEncoder, contaRepository);

        assertThrows(RegraNegocioException.class, () -> service.eliminar(4));
    }
}
