package _x3play.main.service;

import _x3play.main.dto.ChaveamentoResponse;
import _x3play.main.dto.PartidaPlayoffResponse;
import _x3play.main.dto.RodadaPlayoffResponse;
import _x3play.main.model.ChaveamentoPartida;
import _x3play.main.model.Equipe;
import _x3play.main.repository.ChaveamentoPartidaRepository;
import _x3play.main.repository.EquipeRepository;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChaveamentoService {

    private static final String CHAVE_A = "A";
    private static final String CHAVE_B = "B";
    private static final String CHAVE_FINAL = "FINAL";

    private final EquipeRepository equipeRepository;
    private final ChaveamentoPartidaRepository partidaRepository;

    public ChaveamentoService(
            EquipeRepository equipeRepository,
            ChaveamentoPartidaRepository partidaRepository
    ) {
        this.equipeRepository = equipeRepository;
        this.partidaRepository = partidaRepository;
    }

    @Transactional(readOnly = true)
    public ChaveamentoResponse obterChaveamentoAtual() {
        List<Equipe> equipesAtuais = equipeRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        List<ChaveamentoPartida> partidas = partidaRepository.findAllByOrderByChaveAscRodadaAscOrdemAsc();

        if (partidas.isEmpty()) {
            return new ChaveamentoResponse(
                    false,
                    null,
                    0,
                    equipesAtuais.size(),
                    false,
                    List.of(),
                    List.of(),
                    null
            );
        }

        return montarResposta(partidas, equipesAtuais);
    }

    @Transactional
    public ChaveamentoResponse sortearChaveamento() {
        List<Equipe> equipes = equipeRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
        if (equipes.size() < 2) {
            throw new IllegalArgumentException(
                    "É necessário cadastrar pelo menos 2 equipes para sortear o chaveamento dos playoffs."
            );
        }

        OffsetDateTime agora = OffsetDateTime.now();
        List<ChaveamentoPartida> novasPartidas = gerarPartidasPlayoffs(equipes, agora);

        partidaRepository.deleteAllInBatch();
        List<ChaveamentoPartida> salvas = partidaRepository.saveAll(novasPartidas);

        return montarResposta(salvas, equipes);
    }

    private List<ChaveamentoPartida> gerarPartidasPlayoffs(List<Equipe> equipes, OffsetDateTime agora) {
        List<ChaveamentoPartida> todas = new ArrayList<>();

        if (equipes.size() == 2) {
            Equipe e1 = equipes.get(0);
            Equipe e2 = equipes.get(1);

            todas.add(new ChaveamentoPartida(
                    CHAVE_A, 1, "Classificado Chave A", 1, "A1",
                    e1.getId(), e1.getNomeTime(), 1,
                    null, "BYE (Avança)", null,
                    true, agora
            ));
            todas.add(new ChaveamentoPartida(
                    CHAVE_B, 1, "Classificado Chave B", 1, "B1",
                    e2.getId(), e2.getNomeTime(), 2,
                    null, "BYE (Avança)", null,
                    true, agora
            ));
            todas.add(new ChaveamentoPartida(
                    CHAVE_FINAL, 2, "Grande Final", 1, "FINAL",
                    e1.getId(), e1.getNomeTime(), 1,
                    e2.getId(), e2.getNomeTime(), 2,
                    false, agora
            ));
            return todas;
        }

        // Pareamento: 1º inscrito x último inscrito, 2º x penúltimo, e assim por diante
        List<SeedPair> paresIniciais = new ArrayList<>();
        int esquerda = 0;
        int direita = equipes.size() - 1;
        while (esquerda < direita) {
            paresIniciais.add(new SeedPair(
                    equipes.get(esquerda), esquerda + 1,
                    equipes.get(direita), direita + 1
            ));
            esquerda++;
            direita--;
        }
        if (esquerda == direita) {
            paresIniciais.add(new SeedPair(
                    equipes.get(esquerda), esquerda + 1,
                    null, null
            ));
        }

        // Divide alternadamente entre Chave A e Chave B (mantendo Seed #1 e Seed #2 em chaves opostas)
        List<SeedPair> paresA = new ArrayList<>();
        List<SeedPair> paresB = new ArrayList<>();
        for (int i = 0; i < paresIniciais.size(); i++) {
            if (i % 2 == 0) {
                paresA.add(paresIniciais.get(i));
            } else {
                paresB.add(paresIniciais.get(i));
            }
        }

        List<ChaveamentoPartida> partidasA = gerarRodadasChave(CHAVE_A, paresA, agora);
        List<ChaveamentoPartida> partidasB = gerarRodadasChave(CHAVE_B, paresB, agora);

        todas.addAll(partidasA);
        todas.addAll(partidasB);

        ChaveamentoPartida ultimaA = partidasA.get(partidasA.size() - 1);
        ChaveamentoPartida ultimaB = partidasB.get(partidasB.size() - 1);
        int rodadaFinal = Math.max(ultimaA.getRodada(), ultimaB.getRodada()) + 1;

        Slot campeaoA = extrairVencedorFinal(ultimaA, "Campeão Chave A");
        Slot campeaoB = extrairVencedorFinal(ultimaB, "Campeão Chave B");

        todas.add(new ChaveamentoPartida(
                CHAVE_FINAL, rodadaFinal, "Grande Final", 1, "FINAL",
                campeaoA.equipeId(), campeaoA.nome(), campeaoA.seed(),
                campeaoB.equipeId(), campeaoB.nome(), campeaoB.seed(),
                false, agora
        ));

        return todas;
    }

    private List<ChaveamentoPartida> gerarRodadasChave(
            String chave,
            List<SeedPair> paresPrimeiraRodada,
            OffsetDateTime agora
    ) {
        List<ChaveamentoPartida> resultado = new ArrayList<>();
        int totalRodadas = calcularTotalRodadas(paresPrimeiraRodada.size());

        List<ChaveamentoPartida> rodadaAtual = new ArrayList<>();
        String nomeRodada1 = nomeDaRodada(chave, 1, totalRodadas);

        for (int i = 0; i < paresPrimeiraRodada.size(); i++) {
            SeedPair par = paresPrimeiraRodada.get(i);
            int ordem = i + 1;
            String codigo = chave + ordem;
            boolean isBye = par.equipe2() == null;

            ChaveamentoPartida partida = new ChaveamentoPartida(
                    chave,
                    1,
                    nomeRodada1,
                    ordem,
                    codigo,
                    par.equipe1().getId(),
                    par.equipe1().getNomeTime(),
                    par.seed1(),
                    isBye ? null : par.equipe2().getId(),
                    isBye ? "BYE (Avança)" : par.equipe2().getNomeTime(),
                    isBye ? null : par.seed2(),
                    isBye,
                    agora
            );
            rodadaAtual.add(partida);
            resultado.add(partida);
        }

        int numeroRodada = 2;
        while (rodadaAtual.size() > 1) {
            List<ChaveamentoPartida> proximaRodada = new ArrayList<>();
            String nomeRodada = nomeDaRodada(chave, numeroRodada, totalRodadas);
            int ordem = 1;

            for (int i = 0; i < rodadaAtual.size(); i += 2) {
                ChaveamentoPartida anterior1 = rodadaAtual.get(i);
                Slot slot1 = extrairVencedor(anterior1);

                String codigo = (numeroRodada == totalRodadas && rodadaAtual.size() <= 2)
                        ? "F" + chave
                        : chave + "R" + numeroRodada + "-" + ordem;

                if (i + 1 < rodadaAtual.size()) {
                    ChaveamentoPartida anterior2 = rodadaAtual.get(i + 1);
                    Slot slot2 = extrairVencedor(anterior2);

                    ChaveamentoPartida partida = new ChaveamentoPartida(
                            chave,
                            numeroRodada,
                            nomeRodada,
                            ordem,
                            codigo,
                            slot1.equipeId(),
                            slot1.nome(),
                            slot1.seed(),
                            slot2.equipeId(),
                            slot2.nome(),
                            slot2.seed(),
                            false,
                            agora
                    );
                    proximaRodada.add(partida);
                    resultado.add(partida);
                } else {
                    ChaveamentoPartida partidaBye = new ChaveamentoPartida(
                            chave,
                            numeroRodada,
                            nomeRodada,
                            ordem,
                            codigo,
                            slot1.equipeId(),
                            slot1.nome(),
                            slot1.seed(),
                            null,
                            "BYE (Avança)",
                            null,
                            true,
                            agora
                    );
                    proximaRodada.add(partidaBye);
                    resultado.add(partidaBye);
                }
                ordem++;
            }

            rodadaAtual = proximaRodada;
            numeroRodada++;
        }

        return resultado;
    }

    private int calcularTotalRodadas(int partidasPrimeiraRodada) {
        int rodadas = 1;
        int atuais = partidasPrimeiraRodada;
        while (atuais > 1) {
            atuais = (atuais + 1) / 2;
            rodadas++;
        }
        return rodadas;
    }

    private String nomeDaRodada(String chave, int rodada, int totalRodadas) {
        if (totalRodadas == 1) {
            return "Semifinal - Chave " + chave;
        }
        if (rodada == totalRodadas) {
            return "Final da Chave " + chave;
        }
        if (rodada == 1) {
            return "1ª Rodada - Chave " + chave;
        }
        return rodada + "ª Rodada - Chave " + chave;
    }

    private Slot extrairVencedor(ChaveamentoPartida partida) {
        if (partida.isBye()) {
            return new Slot(partida.getEquipe1Id(), partida.getEquipe1Nome(), partida.getEquipe1Seed());
        }
        return new Slot(null, "Vencedor " + partida.getCodigoJogo(), null);
    }

    private Slot extrairVencedorFinal(ChaveamentoPartida partida, String tituloFallback) {
        if (partida.isBye() && partida.getEquipe1Id() != null) {
            return new Slot(partida.getEquipe1Id(), partida.getEquipe1Nome(), partida.getEquipe1Seed());
        }
        return new Slot(null, tituloFallback + " (" + partida.getCodigoJogo() + ")", null);
    }

    private ChaveamentoResponse montarResposta(
            List<ChaveamentoPartida> partidas,
            List<Equipe> equipesAtuais
    ) {
        OffsetDateTime geradoEm = partidas.get(0).getGeradoEm();

        List<RodadaPlayoffResponse> chaveA = agruparRodadas(partidas, CHAVE_A);
        List<RodadaPlayoffResponse> chaveB = agruparRodadas(partidas, CHAVE_B);

        PartidaPlayoffResponse grandeFinal = partidas.stream()
                .filter(p -> CHAVE_FINAL.equals(p.getChave()))
                .findFirst()
                .map(PartidaPlayoffResponse::fromEntity)
                .orElse(null);

        Map<Long, String> equipesNoChaveamento = new LinkedHashMap<>();
        for (ChaveamentoPartida p : partidas) {
            if (p.getRodada() == 1 && (CHAVE_A.equals(p.getChave()) || CHAVE_B.equals(p.getChave()))) {
                if (p.getEquipe1Id() != null) {
                    equipesNoChaveamento.put(p.getEquipe1Id(), p.getEquipe1Nome());
                }
                if (p.getEquipe2Id() != null) {
                    equipesNoChaveamento.put(p.getEquipe2Id(), p.getEquipe2Nome());
                }
            }
        }

        Map<Long, String> equipesAtuaisMap = new LinkedHashMap<>();
        for (Equipe e : equipesAtuais) {
            equipesAtuaisMap.put(e.getId(), e.getNomeTime());
        }

        boolean desatualizado = !equipesNoChaveamento.equals(equipesAtuaisMap);

        return new ChaveamentoResponse(
                true,
                geradoEm,
                equipesNoChaveamento.size(),
                equipesAtuais.size(),
                desatualizado,
                chaveA,
                chaveB,
                grandeFinal
        );
    }

    private List<RodadaPlayoffResponse> agruparRodadas(List<ChaveamentoPartida> partidas, String chave) {
        Map<Integer, List<ChaveamentoPartida>> porRodada = new TreeMap<>();
        for (ChaveamentoPartida p : partidas) {
            if (chave.equals(p.getChave())) {
                porRodada.computeIfAbsent(p.getRodada(), k -> new ArrayList<>()).add(p);
            }
        }

        List<RodadaPlayoffResponse> rodadas = new ArrayList<>();
        for (Map.Entry<Integer, List<ChaveamentoPartida>> entry : porRodada.entrySet()) {
            List<ChaveamentoPartida> lista = entry.getValue();
            String nomeRodada = lista.get(0).getNomeRodada();
            List<PartidaPlayoffResponse> dtos = lista.stream()
                    .map(PartidaPlayoffResponse::fromEntity)
                    .toList();
            rodadas.add(new RodadaPlayoffResponse(entry.getKey(), nomeRodada, dtos));
        }
        return rodadas;
    }

    private record SeedPair(Equipe equipe1, Integer seed1, Equipe equipe2, Integer seed2) {
    }

    private record Slot(Long equipeId, String nome, Integer seed) {
    }
}
