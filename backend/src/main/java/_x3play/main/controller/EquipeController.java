package _x3play.main.controller;

import _x3play.main.dto.EquipeRequest;
import _x3play.main.dto.EquipeResponse;
import _x3play.main.service.EquipeService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/equipes")
public class EquipeController {

    private final EquipeService equipeService;

    public EquipeController(EquipeService equipeService) {
        this.equipeService = equipeService;
    }

    @PostMapping
    public ResponseEntity<EquipeResponse> criar(@Valid @RequestBody EquipeRequest request) {
        EquipeResponse equipeSalva = equipeService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(equipeSalva);
    }

    @GetMapping
    public ResponseEntity<List<EquipeResponse>> listarTodas() {
        return ResponseEntity.ok(equipeService.listarTodas());
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipeResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody EquipeRequest request
    ) {
        return ResponseEntity.ok(equipeService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        equipeService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
