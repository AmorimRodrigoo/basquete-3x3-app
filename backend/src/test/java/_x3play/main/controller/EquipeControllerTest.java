package _x3play.main.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import _x3play.main.dto.EquipeRequest;
import _x3play.main.dto.EquipeResponse;
import _x3play.main.exception.GlobalExceptionHandler;
import _x3play.main.service.EquipeService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class EquipeControllerTest {

    @Mock
    private EquipeService equipeService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new EquipeController(equipeService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void deveCriarEquipeERetornar201() throws Exception {
        EquipeResponse resposta = new EquipeResponse(1L, "Street Kings", "Lucas Silva", "São Paulo");
        when(equipeService.criar(any(EquipeRequest.class))).thenReturn(resposta);

        String payload = """
                {
                  "nomeTime": "Street Kings",
                  "capitao": "Lucas Silva",
                  "cidade": "São Paulo"
                }
                """;

        mockMvc.perform(post("/api/equipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nomeTime").value("Street Kings"))
                .andExpect(jsonPath("$.capitao").value("Lucas Silva"))
                .andExpect(jsonPath("$.cidade").value("São Paulo"));
    }

    @Test
    void deveListarEquipesERetornar200() throws Exception {
        List<EquipeResponse> equipes = List.of(
                new EquipeResponse(1L, "Street Kings", "Lucas Silva", "São Paulo"),
                new EquipeResponse(2L, "Quadra Sul", "Marina Costa", "Curitiba")
        );
        when(equipeService.listarTodas()).thenReturn(equipes);

        mockMvc.perform(get("/api/equipes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nomeTime").value("Street Kings"))
                .andExpect(jsonPath("$[1].cidade").value("Curitiba"));
    }

    @Test
    void deveRetornar400QuandoCamposObrigatoriosFaltarem() throws Exception {
        String payloadInvalido = """
                {
                  "nomeTime": "",
                  "capitao": "",
                  "cidade": ""
                }
                """;

        mockMvc.perform(post("/api/equipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.nomeTime").exists())
                .andExpect(jsonPath("$.campos.capitao").exists())
                .andExpect(jsonPath("$.campos.cidade").exists());
    }
}
