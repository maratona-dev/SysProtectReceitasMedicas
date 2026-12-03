package com.sysprotect.receitasmedicas.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sysprotect.receitasmedicas.dto.request.TalaoAtivoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.TalaoAtivoResponseDto;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.mapper.TalaoAtivoMapper;
import com.sysprotect.receitasmedicas.model.AppUser;
import com.sysprotect.receitasmedicas.model.TalaoAtivo;
import com.sysprotect.receitasmedicas.model.UnidadeGestora;
import com.sysprotect.receitasmedicas.repository.TalaoAtivoRepository;
import com.sysprotect.receitasmedicas.repository.UnidadeGestoraRepository;

@Service
@Transactional
public class TalaoAtivoServiceImpl implements TalaoAtivoService {

    private final TalaoAtivoRepository talaoAtivoRepository;
    private final UnidadeGestoraRepository unidadeGestoraRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final TalaoAtivoMapper talaoAtivoMapper;

    public TalaoAtivoServiceImpl(
            TalaoAtivoRepository talaoAtivoRepository,
            UnidadeGestoraRepository unidadeGestoraRepository,
            UsuarioAutenticadoService usuarioAutenticadoService,
            TalaoAtivoMapper talaoAtivoMapper) {
        this.talaoAtivoRepository = talaoAtivoRepository;
        this.unidadeGestoraRepository = unidadeGestoraRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
        this.talaoAtivoMapper = talaoAtivoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TalaoAtivoResponseDto> findAll(Pageable pageable) {
        return talaoAtivoRepository.findAll(pageable).map(talaoAtivoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TalaoAtivoResponseDto> findAll(Pageable pageable, UUID unidadeGestoraId, String serie) {
        PredicateSpecification<TalaoAtivo> filtros = PredicateSpecification.unrestricted();

        if (unidadeGestoraId != null) {
            filtros = filtros.and((from, builder) ->
                    builder.equal(from.get("unidadeGestora").get("id"), unidadeGestoraId));
        }

        if (serie != null && !serie.isBlank()) {
            String serieFiltro = serie.trim().toUpperCase();
            filtros = filtros.and((from, builder) ->
                    builder.equal(builder.upper(from.get("serie")), serieFiltro));
        }

        return talaoAtivoRepository
                .findBy(filtros, query -> query.page(pageable))
                .map(talaoAtivoMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TalaoAtivoResponseDto findById(UUID id) {
        return talaoAtivoMapper.toResponse(findTalaoById(id));
    }

    @Override
    public TalaoAtivoResponseDto create(TalaoAtivoRequestDto dto) {
        validarFaixaNumeracao(dto.numeracaoInicial(), dto.numeracaoFinal());
        UnidadeGestora unidadeGestora = validarUnidadeGestoraEAcesso(dto.unidadeGestoraId());
        String serie = dto.serie().trim().toUpperCase();

        if (talaoAtivoRepository.existsFaixaSobreposta(
                dto.unidadeGestoraId(), serie, dto.numeracaoInicial(), dto.numeracaoFinal())) {
            throw new RegraDeNegocioException(
                    "talaoAtivo.faixa.sobreposta", serie, dto.numeracaoInicial(), dto.numeracaoFinal());
        }

        AppUser usuario = usuarioAutenticadoService.obterUsuarioAutenticado();
        TalaoAtivo talao = talaoAtivoMapper.toModel(dto);
        talao.setUnidadeGestora(unidadeGestora);
        talao.setSerie(serie);
        talao.setUsuarioCadastro(usuario);

        return talaoAtivoMapper.toResponse(talaoAtivoRepository.save(talao));
    }

    @Override
    public TalaoAtivoResponseDto update(UUID id, TalaoAtivoRequestDto dto) {
        TalaoAtivo talao = findTalaoById(id);
        validarFaixaNumeracao(dto.numeracaoInicial(), dto.numeracaoFinal());
        UnidadeGestora unidadeGestora = validarUnidadeGestoraEAcesso(dto.unidadeGestoraId());
        String serie = dto.serie().trim().toUpperCase();

        if (talaoAtivoRepository.existsFaixaSobrepostaExcluindoId(
                dto.unidadeGestoraId(), serie, dto.numeracaoInicial(), dto.numeracaoFinal(), id)) {
            throw new RegraDeNegocioException(
                    "talaoAtivo.faixa.sobreposta", serie, dto.numeracaoInicial(), dto.numeracaoFinal());
        }

        AppUser usuario = usuarioAutenticadoService.obterUsuarioAutenticado();
        talaoAtivoMapper.updateModel(dto, talao);
        talao.setUnidadeGestora(unidadeGestora);
        talao.setSerie(serie);
        talao.setUsuarioAlteracao(usuario);

        return talaoAtivoMapper.toResponse(talaoAtivoRepository.save(talao));
    }

    @Override
    public void delete(UUID id) {
        TalaoAtivo talao = findTalaoById(id);
        usuarioAutenticadoService.validarVinculoUnidadeGestora(talao.getUnidadeGestora().getId());
        talaoAtivoRepository.delete(talao);
    }

    private TalaoAtivo findTalaoById(UUID id) {
        return talaoAtivoRepository.findComDetalhesById(id)
                .orElseThrow(() -> new RegistroNaoEncontradoException("talaoAtivo.notfound", id));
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
            throw new RegraDeNegocioException("talaoAtivo.faixa.invalida", numeracaoInicial, numeracaoFinal);
        }
    }
}
