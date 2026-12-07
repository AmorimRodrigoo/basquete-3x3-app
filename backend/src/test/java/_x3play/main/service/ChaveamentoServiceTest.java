package _x3play.main.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import _x3play.main.dto.ChaveamentoResponse;
import _x3play.main.dto.PartidaPlayoffResponse;
import _x3play.main.model.ChaveamentoPartida;
import _x3play.main.model.Equipe;
import _x3play.main.repository.ChaveamentoPartidaRepository;
import _x3play.main.repository.EquipeRepository;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class ChaveamentoServiceTest {

    @Mock
    private EquipeRepository equipeRepository;

    @Mock
    private ChaveamentoPartidaRepository partidaRepository;

    @InjectMocks
    private ChaveamentoService chaveamentoService;

    private List<Equipe> criarEquipes(int quantidade) {
        List<Equipe> equipes = new ArrayList<>();
        for (int i = 1; i <= quantidade; i++) {
            Equipe e = new Equipe("Time " + i, "Capitão " + i, "Cidade " + i);
            e.setId((long) i);
            equipes.add(e);
        }
        return equipes;
    }

    @Test
    void deveSortear8EquipesDividindoEmChaveAeChaveBComPrimeiroContraUltimo() {
        List<Equipe> equipes = criarEquipes(8);
        when(equipeRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))).thenReturn(equipes);
        when(partidaRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        ChaveamentoResponse resposta = chaveamentoService.sortearChaveamento();

        verify(partidaRepository).deleteAllInBatch();
        assertThat(resposta.gerado()).isTrue();
        assertThat(resposta.desatualizado()).isFalse();
        assertThat(resposta.totalEquipes()).isEqualTo(8);

        // Chave A: 1ª rodada tem 1x8 e 3x6; 2ª rodada tem Final da Chave A
        assertThat(resposta.chaveA()).hasSize(2);
        List<PartidaPlayoffResponse> rodada1A = resposta.chaveA().get(0).partidas();
        assertThat(rodada1A).hasSize(2);
        assertThat(rodada1A.get(0).equipe1Id()).isEqualTo(1L);
        assertThat(rodada1A.get(0).equipe2Id()).isEqualTo(8L);
        assertThat(rodada1A.get(1).equipe1Id()).isEqualTo(3L);
        assertThat(rodada1A.get(1).equipe2Id()).isEqualTo(6L);

        // Chave B: 1ª rodada tem 2x7 e 4x5; 2ª rodada tem Final da Chave B
        assertThat(resposta.chaveB()).hasSize(2);
        List<PartidaPlayoffResponse> rodada1B = resposta.chaveB().get(0).partidas();
        assertThat(rodada1B).hasSize(2);
        assertThat(rodada1B.get(0).equipe1Id()).isEqualTo(2L);
        assertThat(rodada1B.get(0).equipe2Id()).isEqualTo(7L);
        assertThat(rodada1B.get(1).equipe1Id()).isEqualTo(4L);
        assertThat(rodada1B.get(1).equipe2Id()).isEqualTo(5L);

        assertThat(resposta.grandeFinal()).isNotNull();
        assertThat(resposta.grandeFinal().codigoJogo()).isEqualTo("FINAL");
    }

    @Test
    void deveSuportarNumeroImparDeEquipesComByeAutomatico() {
        List<Equipe> equipes = criarEquipes(5);
        when(equipeRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))).thenReturn(equipes);
        when(partidaRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        ChaveamentoResponse resposta = chaveamentoService.sortearChaveamento();

        assertThat(resposta.totalEquipes()).isEqualTo(5);
        // 1x5 (A1), 2x4 (B1), 3xBYE (A2)
        List<PartidaPlayoffResponse> rodada1A = resposta.chaveA().get(0).partidas();
        assertThat(rodada1A).hasSize(2);
        assertThat(rodada1A.get(0).equipe1Id()).isEqualTo(1L);
        assertThat(rodada1A.get(0).equipe2Id()).isEqualTo(5L);
        assertThat(rodada1A.get(1).equipe1Id()).isEqualTo(3L);
        assertThat(rodada1A.get(1).bye()).isTrue();

        // Na 2ª rodada da Chave A, Time 3 já aparece classificado pelo BYE
        PartidaPlayoffResponse finalA = resposta.chaveA().get(1).partidas().get(0);
        assertThat(finalA.equipe2Id()).isEqualTo(3L);
        assertThat(finalA.equipe2Nome()).isEqualTo("Time 3");
    }

    @Test
    void deveMarcarChaveamentoComoDesatualizadoQuandoEquipesMudarem() {
        List<Equipe> quatroEquipes = criarEquipes(4);
        List<ChaveamentoPartida> partidasSalvas = new ArrayList<>();
        when(equipeRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))).thenReturn(quatroEquipes);
        when(partidaRepository.saveAll(anyList())).thenAnswer(inv -> {
            partidasSalvas.clear();
            partidasSalvas.addAll(inv.getArgument(0));
            return partidasSalvas;
        });

        chaveamentoService.sortearChaveamento();

        // Simula adição de uma 5ª equipe
        when(equipeRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))).thenReturn(criarEquipes(5));
        when(partidaRepository.findAllByOrderByChaveAscRodadaAscOrdemAsc()).thenReturn(partidasSalvas);

        ChaveamentoResponse atual = chaveamentoService.obterChaveamentoAtual();

        assertThat(atual.gerado()).isTrue();
        assertThat(atual.totalEquipes()).isEqualTo(4);
        assertThat(atual.totalEquipesAtuais()).isEqualTo(5);
        assertThat(atual.desatualizado()).isTrue();
    }

    @Test
    void deveRejeitarSorteioComMenosDeDuasEquipes() {
        when(equipeRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))).thenReturn(criarEquipes(1));

        assertThatThrownBy(() -> chaveamentoService.sortearChaveamento())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pelo menos 2 equipes");
    }
}
