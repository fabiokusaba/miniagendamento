package dev.fabiokusaba.miniagendamento.service;

import dev.fabiokusaba.miniagendamento.dto.AgendamentoCreateRequest;
import dev.fabiokusaba.miniagendamento.dto.AgendamentoResponse;
import dev.fabiokusaba.miniagendamento.dto.AgendamentoUpdateRequest;
import dev.fabiokusaba.miniagendamento.mapper.AgendamentoMapper;
import dev.fabiokusaba.miniagendamento.model.Agendamento;
import dev.fabiokusaba.miniagendamento.model.StatusAgendamento;
import dev.fabiokusaba.miniagendamento.repository.AgendamentoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AgendamentoService {
    private final AgendamentoRepository repository;

    public AgendamentoService(AgendamentoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public AgendamentoResponse criar(@Valid AgendamentoCreateRequest request) {
        validarIntervalo(request.dataInicio(), request.dataFim());
        verificarConflito(request.usuario(), request.dataInicio(), request.dataFim(), null);
        var entity = AgendamentoMapper.toEntity(request);
        repository.save(entity);
        return AgendamentoMapper.toResponse(entity);
    }

    @Transactional
    public AgendamentoResponse atualizar(Long id, @Valid AgendamentoUpdateRequest request) {
        var entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado"));
        AgendamentoMapper.merge(entity, request);
        validarIntervalo(entity.getDataInicio(), entity.getDataFim());
        verificarConflito(entity.getUsuario(), entity.getDataInicio(), entity.getDataFim(), entity.getId());
        repository.save(entity);
        return AgendamentoMapper.toResponse(entity);
    }

    @Transactional
    public AgendamentoResponse cancelar(Long id) {
        var entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado"));
        entity.setStatus(StatusAgendamento.CANCELADO);
        repository.save(entity);
        return AgendamentoMapper.toResponse(entity);
    }

    @Transactional
    public AgendamentoResponse concluir(Long id) {
        var entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado"));
        entity.setStatus(StatusAgendamento.CONCLUIDO);
        repository.save(entity);
        return AgendamentoMapper.toResponse(entity);
    }

    public AgendamentoResponse buscarPorId(Long id) {
        var entity = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado"));
        return AgendamentoMapper.toResponse(entity);
    }

    private void validarIntervalo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || !inicio.isBefore(fim)) {
            throw new IllegalArgumentException("Intervalo inválido: dataInicio deve ser anterior a dataFim");
        }
    }

    private void verificarConflito(String usuario, LocalDateTime inicio, LocalDateTime fim, Long id) {
        if (repository.existsConflict(usuario, inicio, fim, id)) {
            throw new IllegalArgumentException("Conflito na agenda: já existe um agendamento nesse período");
        }
    }
}
