package com.sysprotect.receitasmedicas.service;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.PredicateSpecification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sysprotect.receitasmedicas.dto.request.TalaoAtivoRequestDto;
import com.sysprotect.receitasmedicas.dto.response.*;
import com.sysprotect.receitasmedicas.exception.RegistroNaoEncontradoException;
import com.sysprotect.receitasmedicas.exception.RegraDeNegocioException;
import com.sysprotect.receitasmedicas.model.*;
import com.sysprotect.receitasmedicas.repository.*;

@Service @Transactional
public class TalaoAtivoServiceImpl implements TalaoAtivoService {
    private final TalaoAtivoRepository repository;
    private final UnidadeGestoraRepository unidadeRepository;
    private final AppUserRepository userRepository;
    public TalaoAtivoServiceImpl(TalaoAtivoRepository repository, UnidadeGestoraRepository unidadeRepository, AppUserRepository userRepository) {
        this.repository = repository; this.unidadeRepository = unidadeRepository; this.userRepository = userRepository;
    }
    @Override @Transactional(readOnly = true)
    public Page<TalaoAtivoResponseDto> findAll(Pageable pageable, UUID unidadeGestoraId, String serie) {
        PredicateSpecification<TalaoAtivo> f = PredicateSpecification.unrestricted();
        if (unidadeGestoraId != null) f = f.and((r, cb) -> cb.equal(r.get("unidadeGestora").get("id"), unidadeGestoraId));
        if (serie != null && !serie.isBlank()) f = f.and((r, cb) -> cb.equal(cb.lower(r.get("serie")), serie.trim().toLowerCase()));
        return repository.findBy(f, q -> q.page(pageable)).map(this::toResponse);
    }
    @Override @Transactional(readOnly = true) public TalaoAtivoResponseDto findById(UUID id) { return toResponse(obter(id)); }
    @Override public TalaoAtivoResponseDto create(TalaoAtivoRequestDto dto) {
        validarFaixa(dto.numeracaoInicial(), dto.numeracaoFinal());
        TalaoAtivo model = new TalaoAtivo(); aplicar(dto, model); model.setUsuarioCadastro(usuarioAtual()); model.setDataCriacao(LocalDateTime.now());
        return toResponse(repository.save(model));
    }
    @Override public TalaoAtivoResponseDto update(UUID id, TalaoAtivoRequestDto dto) {
        validarFaixa(dto.numeracaoInicial(), dto.numeracaoFinal()); TalaoAtivo model = obter(id); aplicar(dto, model);
        model.setUsuarioAlteracao(usuarioAtual()); model.setDataAlteracao(LocalDateTime.now()); return toResponse(repository.save(model));
    }
    @Override public void delete(UUID id) { repository.delete(obter(id)); }
    private void aplicar(TalaoAtivoRequestDto dto, TalaoAtivo model) {
        model.setUnidadeGestora(unidadeRepository.findById(dto.unidadeGestoraId()).orElseThrow(() -> new RegistroNaoEncontradoException("unidadeGestora.notfound", dto.unidadeGestoraId())));
        model.setSerie(dto.serie().trim()); model.setNumeracaoInicial(dto.numeracaoInicial()); model.setNumeracaoFinal(dto.numeracaoFinal()); model.setObservacao(dto.observacao());
    }
    private void validarFaixa(Integer inicial, Integer fin) { if (inicial != null && fin != null && inicial > fin) throw new RegraDeNegocioException("talao.faixa.invalida", inicial, fin); }
    private TalaoAtivo obter(UUID id) { return repository.findById(id).orElseThrow(() -> new RegistroNaoEncontradoException("talaoAtivo.notfound", id)); }
    private AppUser usuarioAtual() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null || "anonymousUser".equals(auth.getName())) throw new RegraDeNegocioException("usuario.autenticacao.obrigatoria");
        return userRepository.findByUsername(auth.getName()).orElseThrow(() -> new RegistroNaoEncontradoException("usuario.notfound", auth.getName()));
    }
    private TalaoAtivoResponseDto toResponse(TalaoAtivo m) { return new TalaoAtivoResponseDto(m.getId(), unidade(m.getUnidadeGestora()), m.getSerie(), m.getNumeracaoInicial(), m.getNumeracaoFinal(), m.getObservacao(), usuario(m.getUsuarioCadastro()), usuario(m.getUsuarioAlteracao()), m.getDataCriacao(), m.getDataAlteracao()); }
    private UnidadeGestoraResponseDto unidade(UnidadeGestora u) { return new UnidadeGestoraResponseDto(u.getId(), u.getCodigo(), u.getNome(), u.getDescricao(), u.getAtivo()); }
    private AppUserResponseDto usuario(AppUser u) {
        if (u == null) return null;
        Set<RoleResponseDto> roles = u.getRoles().stream().map(r -> new RoleResponseDto(r.getId(), r.getName(), r.isEnabled())).collect(java.util.stream.Collectors.toSet());
        Set<UnidadeGestoraResponseDto> unidades = u.getUnidadesGestoras().stream().map(this::unidade).collect(java.util.stream.Collectors.toSet());
        return new AppUserResponseDto(u.getId(), u.getUsername(), u.getFullName(), u.isEnabled(), roles, unidades);
    }
}
