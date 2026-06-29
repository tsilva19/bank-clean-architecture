package br.com.banco.infrastructure.scheduler;

import br.com.banco.domain.model.Boleto;
import br.com.banco.domain.model.enums.StatusBoleto;
import br.com.banco.domain.port.in.GerenciarBoletoUseCase;
import br.com.banco.domain.port.out.BoletoRepositoryPort;
import br.com.banco.domain.port.out.ContaRepositoryPort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class BoletoScheduler {

    private final BoletoRepositoryPort boletoRepository;
    private final ContaRepositoryPort contaRepository;
    private final GerenciarBoletoUseCase boletoUseCase;

    public BoletoScheduler(BoletoRepositoryPort boletoRepository,
                           ContaRepositoryPort contaRepository,
                           GerenciarBoletoUseCase boletoUseCase) {
        this.boletoRepository = boletoRepository;
        this.contaRepository = contaRepository;
        this.boletoUseCase = boletoUseCase;
    }

    // Equivalente ao @Schedule(hour="0") do EJB — executa à meia-noite
    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void verificarBoletosVencidos() {
        System.out.println("[Scheduler] Verificando boletos vencidos - " + LocalDateTime.now());

        List<Boleto> vencidos = boletoRepository.listarPendentesVencidos();
        if (vencidos.isEmpty()) {
            System.out.println("[Scheduler] Nenhum boleto vencido.");
            return;
        }

        vencidos.forEach(boleto -> {
            boleto.marcarComoVencido();
            boletoRepository.salvar(boleto);
        });

        System.out.printf("[Scheduler] %d boleto(s) marcado(s) como VENCIDO.%n", vencidos.size());
    }

    // Equivalente ao @Schedule(minute="0", hour="*") — todo hora
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void reprocessarBoletosComErro() {
        List<Boleto> comErro = boletoRepository.listarPorStatusComLimite(StatusBoleto.ERRO, 10);
        if (comErro.isEmpty()) return;

        System.out.printf("[Scheduler] Reprocessando %d boleto(s) com erro.%n", comErro.size());

        comErro.forEach(boleto -> {
            boleto.resetarParaPendente();
            boletoRepository.salvar(boleto);
            boletoUseCase.processarAsync(boleto.getId());
        });
    }

    // Equivalente ao @Schedule(minute="*/5") — a cada 5 minutos
    @Scheduled(fixedRate = 300_000)
    public void healthCheck() {
        long totalContas = contaRepository.contarAtivas();
        long pendentes = boletoRepository.contarPorStatus(StatusBoleto.PENDENTE);

        System.out.printf("[Scheduler] HEALTH [%s] | Contas: %d | Pendentes: %d%n",
            LocalDateTime.now(), totalContas, pendentes);
    }
}
