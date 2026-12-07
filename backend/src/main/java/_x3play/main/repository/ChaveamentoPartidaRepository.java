package _x3play.main.repository;

import _x3play.main.model.ChaveamentoPartida;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChaveamentoPartidaRepository extends JpaRepository<ChaveamentoPartida, Long> {

    List<ChaveamentoPartida> findAllByOrderByChaveAscRodadaAscOrdemAsc();
}
