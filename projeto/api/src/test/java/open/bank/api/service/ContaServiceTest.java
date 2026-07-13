package open.bank.api.service;

import open.bank.api.model.Conta;
import open.bank.api.repository.ContaRepository;
import open.bank.api.repository.FuncionarioRepository;
import open.bank.api.repository.TipoContaRepository;
import open.bank.api.repository.TransacaoRepository;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.Optional;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ContaServiceTest {

    @Test
    void eliminarContaRemoveTransacoesAntesDaConta() {
        ContaRepository contaRepository = mock(ContaRepository.class);
        TipoContaRepository tipoContaRepository = mock(TipoContaRepository.class);
        TransacaoRepository transacaoRepository = mock(TransacaoRepository.class);
        ClienteService clienteService = mock(ClienteService.class);
        FuncionarioRepository funcionarioRepository = mock(FuncionarioRepository.class);
        Conta conta = new Conta();

        when(contaRepository.findById(7)).thenReturn(Optional.of(conta));

        new ContaService(contaRepository, tipoContaRepository, transacaoRepository, clienteService, funcionarioRepository)
                .eliminarConta(7);

        InOrder ordem = inOrder(transacaoRepository, contaRepository);
        ordem.verify(transacaoRepository).deleteByContaId(7);
        ordem.verify(contaRepository).delete(conta);
    }
}
