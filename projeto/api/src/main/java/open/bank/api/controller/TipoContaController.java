package open.bank.api.controller;

import jakarta.validation.Valid;
import open.bank.api.dto.TipoContaRequest;
import open.bank.api.dto.TipoContaResponse;
import open.bank.api.model.TipoConta;
import open.bank.api.repository.TipoContaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tipos-conta")
public class TipoContaController {

    private final TipoContaRepository tipoContaRepository;

    public TipoContaController(TipoContaRepository tipoContaRepository) {
        this.tipoContaRepository = tipoContaRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TipoContaResponse criar(@Valid @RequestBody TipoContaRequest request) {
        TipoConta tipoConta = new TipoConta();
        tipoConta.setNomeTipo(request.nomeTipo().trim());
        tipoConta.setDescricao(request.descricao());

        return TipoContaResponse.fromEntity(tipoContaRepository.save(tipoConta));
    }

    @GetMapping
    public List<TipoContaResponse> listar() {
        return tipoContaRepository.findAll().stream()
                .map(TipoContaResponse::fromEntity)
                .toList();
    }
}
