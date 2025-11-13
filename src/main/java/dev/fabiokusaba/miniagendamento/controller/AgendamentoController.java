package dev.fabiokusaba.miniagendamento.controller;

import dev.fabiokusaba.miniagendamento.dto.AgendamentoCreateRequest;
import dev.fabiokusaba.miniagendamento.dto.AgendamentoResponse;
import dev.fabiokusaba.miniagendamento.dto.AgendamentoUpdateRequest;
import dev.fabiokusaba.miniagendamento.service.AgendamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {
    private final AgendamentoService service;

    public AgendamentoController(AgendamentoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<AgendamentoResponse> criar(@Valid @RequestBody AgendamentoCreateRequest request) {
        var novoAgendamento = service.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoAgendamento);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AgendamentoResponse> atualizar(@PathVariable("id") Long id,
                                                         @Valid @RequestBody AgendamentoUpdateRequest request) {
        var agendamentoAtualizado = service.atualizar(id, request);
        return ResponseEntity.ok(agendamentoAtualizado);
    }

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<AgendamentoResponse> cancelar(@PathVariable("id") Long id) {
        var agendamentoCancelado = service.cancelar(id);
        return ResponseEntity.ok(agendamentoCancelado);
    }

    @PutMapping("/{id}/concluir")
    public ResponseEntity<AgendamentoResponse> concluir(@PathVariable("id") Long id) {
        var agendamentoConcluido = service.concluir(id);
        return ResponseEntity.ok(agendamentoConcluido);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AgendamentoResponse> buscarPorId(@PathVariable("id") Long id) {
        var agendamento = service.buscarPorId(id);
        return ResponseEntity.ok(agendamento);
    }
}
