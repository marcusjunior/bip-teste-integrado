package com.example.backend.application.controller;

import com.example.backend.application.dto.BeneficioRequest;
import com.example.backend.application.dto.BeneficioResponse;
import com.example.backend.application.dto.TransferenciaRequest;
import com.example.backend.application.mapper.BeneficioDtoMapper;
import com.example.backend.domain.model.Beneficio;
import com.example.backend.domain.port.in.BeneficioUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/beneficios")
@CrossOrigin(origins = "*")
@Tag(name = "Benefícios", description = "API de gerenciamento de benefícios")
public class BeneficioController {

    private static final Logger logger = LoggerFactory.getLogger(BeneficioController.class);

    private final BeneficioUseCase beneficioUseCase;
    private final BeneficioDtoMapper mapper;

    public BeneficioController(BeneficioUseCase beneficioUseCase, BeneficioDtoMapper mapper) {
        this.beneficioUseCase = beneficioUseCase;
        this.mapper = mapper;
    }

    @GetMapping
    @Operation(summary = "Listar todos os benefícios")
    public ResponseEntity<List<BeneficioResponse>> findAll() {
        logger.info("GET /api/v1/beneficios - Listando todos os benefícios");
        List<BeneficioResponse> beneficios = beneficioUseCase.listarTodos().stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
        logger.info("Retornando {} benefícios", beneficios.size());
        return ResponseEntity.ok(beneficios);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar benefício por ID")
    public ResponseEntity<BeneficioResponse> findById(@PathVariable Long id) {
        logger.info("GET /api/v1/beneficios/{} - Buscando benefício", id);
        Beneficio beneficio = beneficioUseCase.buscarPorId(id);
        return ResponseEntity.ok(mapper.toResponse(beneficio));
    }

    @PostMapping
    @Operation(summary = "Criar novo benefício")
    public ResponseEntity<BeneficioResponse> create(@Valid @RequestBody BeneficioRequest request) {
        logger.info("POST /api/v1/beneficios - Criando benefício: {}", request.getNome());
        Beneficio beneficio = mapper.toDomain(request);
        Beneficio created = beneficioUseCase.criar(beneficio);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar benefício existente")
    public ResponseEntity<BeneficioResponse> update(@PathVariable Long id, @Valid @RequestBody BeneficioRequest request) {
        logger.info("PUT /api/v1/beneficios/{} - Atualizando benefício", id);
        Beneficio beneficio = mapper.toDomain(request);
        Beneficio updated = beneficioUseCase.atualizar(id, beneficio);
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover benefício")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        logger.info("DELETE /api/v1/beneficios/{} - Removendo benefício", id);
        beneficioUseCase.remover(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/transferir")
    @Operation(summary = "Transferir valor entre benefícios")
    public ResponseEntity<Void> transfer(@Valid @RequestBody TransferenciaRequest request) {
        logger.info("POST /api/v1/beneficios/transferir - Transferência: {} -> {}, valor: {}",
                request.getOrigemId(), request.getDestinoId(), request.getValor());
        beneficioUseCase.transferir(request.getOrigemId(), request.getDestinoId(), request.getValor());
        return ResponseEntity.ok().build();
    }
}

