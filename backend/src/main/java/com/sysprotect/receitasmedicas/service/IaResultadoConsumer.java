package com.sysprotect.receitasmedicas.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.config.RabbitMQConfig;
import com.sysprotect.receitasmedicas.dto.response.IaResultadoResponseDto;
import com.sysprotect.receitasmedicas.enums.CategoriaFraude;
import com.sysprotect.receitasmedicas.enums.SituacaoAnalise;
import com.sysprotect.receitasmedicas.model.Fraude;
import com.sysprotect.receitasmedicas.model.Receita;
import com.sysprotect.receitasmedicas.repository.FraudeRepository;
import com.sysprotect.receitasmedicas.repository.ReceitaRepository;
import com.sysprotect.receitasmedicas.repository.TipoFraudeRepository;

@Service
public class IaResultadoConsumer {

    private static final Logger log = LoggerFactory.getLogger(IaResultadoConsumer.class);

    private final ReceitaRepository receitaRepository;
    private final FraudeRepository fraudeRepository;
    private final TipoFraudeRepository tipoFraudeRepository;

    public IaResultadoConsumer(
            ReceitaRepository receitaRepository,
            FraudeRepository fraudeRepository,
            TipoFraudeRepository tipoFraudeRepository) {
        this.receitaRepository = receitaRepository;
        this.fraudeRepository = fraudeRepository;
        this.tipoFraudeRepository = tipoFraudeRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_IA_RESPOSTA)
    @Transactional
    public void consumirResultado(IaResultadoResponseDto resultado) {
        if (resultado == null || resultado.receitaId() == null) {
            log.warn("Mensagem de resultado IA recebida sem receitaId válido");
            return;
        }

        Receita receita = receitaRepository.findById(resultado.receitaId()).orElse(null);
        if (receita == null) {
            log.warn("Receita {} não encontrada ao processar retorno da IA", resultado.receitaId());
            return;
        }

        if (!resultado.fraude()) {
            return;
        }

        List<Fraude> existentes = fraudeRepository.findByReceitaId(receita.getId());

        if (resultado.fraudes() != null) {
            for (IaResultadoResponseDto.FraudeDto fraudeDto : resultado.fraudes()) {
                registrarFraudeSeNova(receita, existentes, fraudeDto);
            }
        }

        if (!Objects.equals(receita.getSituacaoAnalise(), SituacaoAnalise.FRAUDE_CONFIRMADA.getCodigo())
                && !Objects.equals(receita.getSituacaoAnalise(), SituacaoAnalise.FALSO_POSITIVO.getCodigo())) {
            receita.setSituacaoAnalise(SituacaoAnalise.FRAUDE_A_CONFIRMAR.getCodigo());
        }

        receitaRepository.save(receita);
    }

    private void registrarFraudeSeNova(
            Receita receita,
            List<Fraude> existentes,
            IaResultadoResponseDto.FraudeDto fraudeDto) {
        if (fraudeDto.codigo() == null || fraudeDto.codigo().isBlank()) {
            return;
        }

        CategoriaFraude categoria;
        try {
            categoria = CategoriaFraude.valueOf(fraudeDto.codigo().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            log.warn("Código de fraude desconhecido retornado pela IA: {}", fraudeDto.codigo());
            return;
        }

        boolean jaRegistrada = existentes.stream()
                .anyMatch(f -> f.getTipoFraude() != null && f.getTipoFraude().getCodigo() == categoria);
        if (jaRegistrada) {
            return;
        }

        tipoFraudeRepository.findByCodigo(categoria).ifPresent(tipoFraude -> {
            Fraude nova = new Fraude();
            nova.setReceita(receita);
            nova.setTipoFraude(tipoFraude);
            nova.setDataDeteccao(LocalDateTime.now());
            nova.setDetalhesEvidencia(fraudeDto.evidencia());
            nova.setResolvida(false);
            fraudeRepository.save(nova);
        });
    }
}
