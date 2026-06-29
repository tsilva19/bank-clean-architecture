package br.com.banco.web.controller;

import br.com.banco.domain.port.in.GerenciarBoletoUseCase;
import br.com.banco.domain.port.in.GerenciarContaUseCase;
import br.com.banco.web.dto.request.CriarContaRequest;
import br.com.banco.web.dto.request.EmitirBoletoRequest;
import br.com.banco.web.dto.response.BoletoResponse;
import br.com.banco.web.dto.response.ContaResponse;
import br.com.banco.web.mapper.BoletoWebMapper;
import br.com.banco.web.mapper.ContaWebMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contas")
public class ContaController {

    private final GerenciarContaUseCase contaUseCase;
    private final GerenciarBoletoUseCase boletoUseCase;
    private final ContaWebMapper contaMapper;
    private final BoletoWebMapper boletoMapper;

    public ContaController(GerenciarContaUseCase contaUseCase,
                           GerenciarBoletoUseCase boletoUseCase,
                           ContaWebMapper contaMapper,
                           BoletoWebMapper boletoMapper) {
        this.contaUseCase = contaUseCase;
        this.boletoUseCase = boletoUseCase;
        this.contaMapper = contaMapper;
        this.boletoMapper = boletoMapper;
    }

    @GetMapping
    public List<ContaResponse> listarContas() {
        return contaUseCase.listarTodas().stream().map(contaMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ContaResponse buscarConta(@PathVariable Long id) {
        return contaUseCase.buscarPorId(id).map(contaMapper::toResponse)
            .orElseThrow(() -> new br.com.banco.domain.exception.ContaNaoEncontradaException(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContaResponse criarConta(@Valid @RequestBody CriarContaRequest request) {
        var conta = contaUseCase.criar(
            request.titular(), request.numeroConta(), request.agencia(), request.tipo());
        return contaMapper.toResponse(conta);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativarConta(@PathVariable Long id) {
        contaUseCase.desativar(id);
    }

    @PutMapping("/{id}/creditar")
    public ResponseEntity<Map<String, Object>> creditar(
            @PathVariable Long id,
            @RequestParam BigDecimal valor) {
        var conta = contaUseCase.creditar(id, valor);
        return ResponseEntity.ok(Map.of(
            "mensagem", "Crédito realizado",
            "novoSaldo", conta.getSaldo()
        ));
    }

    @PutMapping("/{id}/debitar")
    public ResponseEntity<Map<String, Object>> debitar(
            @PathVariable Long id,
            @RequestParam BigDecimal valor) {
        var conta = contaUseCase.debitar(id, valor);
        return ResponseEntity.ok(Map.of(
            "mensagem", "Débito realizado",
            "novoSaldo", conta.getSaldo()
        ));
    }

    @PostMapping("/{id}/boletos")
    @ResponseStatus(HttpStatus.CREATED)
    public BoletoResponse emitirBoleto(
            @PathVariable Long id,
            @Valid @RequestBody EmitirBoletoRequest request) {
        var boleto = boletoUseCase.emitir(
            id, request.valor(), request.vencimento(), request.beneficiario());
        return boletoMapper.toResponse(boleto);
    }

    @GetMapping("/{id}/boletos")
    public List<BoletoResponse> listarBoletos(@PathVariable Long id) {
        return boletoUseCase.listarPorConta(id).stream().map(boletoMapper::toResponse).toList();
    }

    @GetMapping("/{id}/boletos/{boletoId}")
    public BoletoResponse buscarBoleto(
            @PathVariable Long id,
            @PathVariable Long boletoId) {
        return boletoUseCase.buscarPorId(boletoId).map(boletoMapper::toResponse)
            .orElseThrow(() -> new br.com.banco.domain.exception.BoletoNaoEncontradoException(boletoId));
    }

    @PostMapping("/{id}/boletos/{boletoId}/processar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, Object> processarBoleto(
            @PathVariable Long id,
            @PathVariable Long boletoId) {
        boletoUseCase.processarAsync(boletoId);
        return Map.of(
            "mensagem", "Boleto enviado para processamento",
            "boletoId", boletoId,
            "status", "PROCESSANDO"
        );
    }

    @PostMapping("/{id}/boletos/{boletoId}/publicar")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, Object> publicarNaFila(
            @PathVariable Long id,
            @PathVariable Long boletoId) {
        boletoUseCase.publicarNaFila(boletoId);
        return Map.of(
            "mensagem", "Boleto publicado na fila RabbitMQ",
            "boletoId", boletoId,
            "fila", "boleto.queue"
        );
    }
}
