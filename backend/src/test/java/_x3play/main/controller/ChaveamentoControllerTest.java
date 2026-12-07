package _x3play.main.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import _x3play.main.dto.ChaveamentoResponse;
import _x3play.main.dto.PartidaPlayoffResponse;
import _x3play.main.dto.RodadaPlayoffResponse;
import _x3play.main.exception.GlobalExceptionHandler;
import _x3play.main.service.ChaveamentoService;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ChaveamentoControllerTest {

    @Mock
    private ChaveamentoService chaveamentoService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ChaveamentoController(chaveamentoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void deveSortearChaveamentoERetornar201() throws Exception {
        PartidaPlayoffResponse jogoA = new PartidaPlayoffResponse(
                1L, "A", 1, "Semifinal - Chave A", 1, "A1",
                1L, "Time 1", 1, 4L, "Time 4", 4, false
        );
        PartidaPlayoffResponse jogoB = new PartidaPlayoffResponse(
                2L, "B", 1, "Semifinal - Chave B", 1, "B1",
                2L, "Time 2", 2, 3L, "Time 3", 3, false
        );
        PartidaPlayoffResponse grandeFinal = new PartidaPlayoffResponse(
                3L, "FINAL", 2, "Grande Final", 1, "FINAL",
                null, "Campeão Chave A (A1)", null, null, "Campeão Chave B (B1)", null, false
        );
        ChaveamentoResponse resposta = new ChaveamentoResponse(
                true,
                OffsetDateTime.now(),
                4,
                4,
                false,
                List.of(new RodadaPlayoffResponse(1, "Semifinal - Chave A", List.of(jogoA))),
                List.of(new RodadaPlayoffResponse(1, "Semifinal - Chave B", List.of(jogoB))),
                grandeFinal
        );

        when(chaveamentoService.sortearChaveamento()).thenReturn(resposta);

        mockMvc.perform(post("/api/chaveamento/sortear"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gerado").value(true))
                .andExpect(jsonPath("$.totalEquipes").value(4))
                .andExpect(jsonPath("$.chaveA[0].partidas[0].equipe1Id").value(1))
                .andExpect(jsonPath("$.chaveA[0].partidas[0].equipe2Id").value(4))
                .andExpect(jsonPath("$.chaveB[0].partidas[0].equipe1Id").value(2))
                .andExpect(jsonPath("$.chaveB[0].partidas[0].equipe2Id").value(3))
                .andExpect(jsonPath("$.grandeFinal.codigoJogo").value("FINAL"));
    }

    @Test
    void deveRetornar400QuandoHouverMenosDeDuasEquipes() throws Exception {
        when(chaveamentoService.sortearChaveamento())
                .thenThrow(new IllegalArgumentException("É necessário cadastrar pelo menos 2 equipes."));

        mockMvc.perform(post("/api/chaveamento/sortear"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("É necessário cadastrar pelo menos 2 equipes."));
    }

    @Test
    void deveObterChaveamentoAtualERetornar200() throws Exception {
        ChaveamentoResponse vazio = new ChaveamentoResponse(
                false, null, 0, 2, false, List.of(), List.of(), null
        );
        when(chaveamentoService.obterChaveamentoAtual()).thenReturn(vazio);

        mockMvc.perform(get("/api/chaveamento"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gerado").value(false))
                .andExpect(jsonPath("$.totalEquipesAtuais").value(2));
    }
}
