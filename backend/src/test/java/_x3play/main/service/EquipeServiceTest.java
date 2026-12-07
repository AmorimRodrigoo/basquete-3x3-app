package _x3play.main.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import _x3play.main.dto.EquipeRequest;
import _x3play.main.dto.EquipeResponse;
import _x3play.main.exception.EquipeNotFoundException;
import _x3play.main.model.Equipe;
import _x3play.main.repository.EquipeRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
class EquipeServiceTest {

    @Mock
    private EquipeRepository equipeRepository;

    @InjectMocks
    private EquipeService equipeService;

    @Test
    void deveSalvarEquipeComTrimNosCampos() {
        Equipe salva = new Equipe("Dunkers 3x3", "Rafael Mendes", "Belo Horizonte");
        salva.setId(10L);
        when(equipeRepository.save(any(Equipe.class))).thenReturn(salva);

        EquipeResponse resultado = equipeService.criar(
                new EquipeRequest("  Dunkers 3x3 ", " Rafael Mendes ", " Belo Horizonte ")
        );

        assertThat(resultado.id()).isEqualTo(10L);
        assertThat(resultado.nomeTime()).isEqualTo("Dunkers 3x3");
        assertThat(resultado.capitao()).isEqualTo("Rafael Mendes");
        assertThat(resultado.cidade()).isEqualTo("Belo Horizonte");
    }

    @Test
    void deveListarEquipesOrdenadasPorIdDesc() {
        Equipe e1 = new Equipe("Time B", "Ana", "Rio de Janeiro");
        e1.setId(2L);
        Equipe e2 = new Equipe("Time A", "Bruno", "São Paulo");
        e2.setId(1L);

        when(equipeRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))).thenReturn(List.of(e1, e2));

        List<EquipeResponse> lista = equipeService.listarTodas();

        assertThat(lista).hasSize(2);
        assertThat(lista.get(0).id()).isEqualTo(2L);
        assertThat(lista.get(1).id()).isEqualTo(1L);
    }

    @Test
    void deveAtualizarEquipeExistenteComTrim() {
        Equipe existente = new Equipe("Time Antigo", "João", "Santos");
        existente.setId(5L);

        when(equipeRepository.findById(5L)).thenReturn(Optional.of(existente));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        EquipeResponse resultado = equipeService.atualizar(
                5L,
                new EquipeRequest("  Time Novo ", " Maria ", " Campinas ")
        );

        assertThat(resultado.id()).isEqualTo(5L);
        assertThat(resultado.nomeTime()).isEqualTo("Time Novo");
        assertThat(resultado.capitao()).isEqualTo("Maria");
        assertThat(resultado.cidade()).isEqualTo("Campinas");
    }

    @Test
    void deveLancarExcecaoAoAtualizarEquipeInexistente() {
        when(equipeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipeService.atualizar(
                999L,
                new EquipeRequest("Time", "Capitão", "Cidade")
        ))
                .isInstanceOf(EquipeNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void deveExcluirEquipeExistente() {
        Equipe existente = new Equipe("Time X", "Lucas", "Curitiba");
        existente.setId(3L);
        when(equipeRepository.findById(3L)).thenReturn(Optional.of(existente));

        equipeService.excluir(3L);

        verify(equipeRepository).delete(existente);
    }
}
