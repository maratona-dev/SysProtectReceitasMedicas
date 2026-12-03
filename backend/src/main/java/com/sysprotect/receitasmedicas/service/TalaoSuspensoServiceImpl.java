package com.sysprotect.receitasmedicas.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.dto.request.TalaoSuspensoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TalaoSuspensoResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.TalaoSuspensoMapper;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.TalaoSuspenso;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.TalaoSuspensoRepository;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;

@Service
@Transactional
public class TalaoSuspensoServiceImpl implements TalaoSuspensoService {

    private final TalaoSuspensoRepository talaoSuspensoRepository;
    private final UnidadeGestoraRepository unidadeGestoraRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final TalaoSuspensoMapper talaoSuspensoMapper;

    public TalaoSuspensoServiceImpl(
            TalaoSuspensoRepository talaoSuspensoRepository,
            UnidadeGestoraRepository unidadeGestoraRepository,
            UsuarioAutenticadoService usuarioAutenticadoService,
            TalaoSuspensoMapper talaoSuspensoMapper) {
        this.talaoSuspensoRepository = talaoSuspensoRepository;
        this.unidadeGestoraRepository = unidadeGestoraRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
        this.talaoSuspensoMapper = talaoSuspensoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TalaoSuspensoResponseDto> findAll(Pageable pageable) {
        return talaoSuspensoRepository.findAll(pageable).map(talaoSuspensoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TalaoSuspensoResponseDto> findAll(Pageable pageable, UUID unidadeGestoraId, String serie) {
        PredicateSpecification<TalaoSuspenso> filtros = PredicateSpecification.unrestricted();

        if (unidadeGestoraId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("unidadeGestora").get("id"), unidadeGestoraId));
        }

        if (serie != null && !serie.isBlank()) {
            String serieFiltro = serie.trim().toUpperCase();
            filtros = filtros.and((from, builder) ->
                    builder.equal(builder.upper(from.get("serie")), serieFiltro));
        }

        return talaoSuspensoRepository
                .findBy(filtros, query -> query.page(pageable))
                .map(talaoSuspensoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TalaoSuspensoResponseDto findById(UUID id) {
        return talaoSuspensoMapper.toResponse(findTalaoById(id));
    }

    @Override
    public TalaoSuspensoResponseDto create(TalaoSuspensoRequestDto dto) {
        validarFaixaNumeracao(dto.numeracaoInicial(), dto.numeracaoFinal());
        UnidadeGestora unidadeGestora = validarUnidadeGestoraEAcesso(dto.unidadeGestoraId());
        String serie = dto.serie().trim().toUpperCase();

        if (talaoSuspensoRepository.existsFaixaSobreposta(
                dto.unidadeGestoraId(), serie, dto.numeracaoInicial(), dto.numeracaoFinal())) {
            throw new RegraDeNegocioException(
                    "talaoSuspenso.faixa.sobreposta", serie, dto.numeracaoInicial(), dto.numeracaoFinal());
        }

        AppUser usuario = usuarioAutenticadoService.obterUsuarioAutenticado();
        TalaoSuspenso talao = talaoSuspensoMapper.toModel(dto);
        talao.setUnidadeGestora(unidadeGestora);
        talao.setSerie(serie);
        talao.setUsuarioCadastro(usuario);

        return talaoSuspensoMapper.toResponse(talaoSuspensoRepository.save(talao));
    }

    @Override
    public TalaoSuspensoResponseDto update(UUID id, TalaoSuspensoRequestDto dto) {
        TalaoSuspenso talao = findTalaoById(id);
        validarFaixaNumeracao(dto.numeracaoInicial(), dto.numeracaoFinal());
        UnidadeGestora unidadeGestora = validarUnidadeGestoraEAcesso(dto.unidadeGestoraId());
        String serie = dto.serie().trim().toUpperCase();

        if (talaoSuspensoRepository.existsFaixaSobrepostaExcluindoId(
                dto.unidadeGestoraId(), serie, dto.numeracaoInicial(), dto.numeracaoFinal(), id)) {
            throw new RegraDeNegocioException(
                    "talaoSuspenso.faixa.sobreposta", serie, dto.numeracaoInicial(), dto.numeracaoFinal());
        }

        AppUser usuario = usuarioAutenticadoService.obterUsuarioAutenticado();
        talaoSuspensoMapper.updateModel(dto, talao);
        talao.setUnidadeGestora(unidadeGestora);
        talao.setSerie(serie);
        talao.setUsuarioAlteracao(usuario);

        return talaoSuspensoMapper.toResponse(talaoSuspensoRepository.save(talao));
    }

    @Override
    public void delete(UUID id) {
        TalaoSuspenso talao = findTalaoById(id);
        usuarioAutenticadoService.validarVinculoUnidadeGestora(talao.getUnidadeGestora().getId());
        talaoSuspensoRepository.delete(talao);
    }

    private TalaoSuspenso findTalaoById(UUID id) {
        return talaoSuspensoRepository.findComDetalhesById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("talaoSuspenso.notfound", id));
    }

    private UnidadeGestora validarUnidadeGestoraEAcesso(UUID unidadeGestoraId) {
        UnidadeGestora unidadeGestora = unidadeGestoraRepository.findById(unidadeGestoraId)
                .orElseThrow(() -> new RegistroNaoEncontradoException("unidadeGestora.notfound", unidadeGestoraId));
        if (!Boolean.TRUE.equals(unidadeGestora.getAtivo())) {
            throw new RegraDeNegocioException("unidadeGestora.inativa", unidadeGestora.getCodigo());
        }
        usuarioAutenticadoService.validarVinculoUnidadeGestora(unidadeGestoraId);
        return unidadeGestora;
    }

    private void validarFaixaNumeracao(Integer numeracaoInicial, Integer numeracaoFinal) {
        if (numeracaoInicial > numeracaoFinal) {
            throw new RegraDeNegocioException("talaoSuspenso.faixa.invalida", numeracaoInicial, numeracaoFinal);
        }
    }
}
