package _x3play.main.controller;

import _x3play.main.dto.ChaveamentoResponse;
import _x3play.main.service.ChaveamentoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chaveamento")
public class ChaveamentoController {

    private final ChaveamentoService chaveamentoService;

    public ChaveamentoController(ChaveamentoService chaveamentoService) {
        this.chaveamentoService = chaveamentoService;
    }

    @GetMapping
    public ResponseEntity<ChaveamentoResponse> obterAtual() {
        return ResponseEntity.ok(chaveamentoService.obterChaveamentoAtual());
    }

    @PostMapping("/sortear")
    public ResponseEntity<ChaveamentoResponse> sortear() {
        ChaveamentoResponse chaveamento = chaveamentoService.sortearChaveamento();
        return ResponseEntity.status(HttpStatus.CREATED).body(chaveamento);
    }
}
