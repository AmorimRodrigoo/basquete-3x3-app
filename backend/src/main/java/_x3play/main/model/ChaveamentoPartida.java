package _x3play.main.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "chaveamento_partidas")
public class ChaveamentoPartida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chave", nullable = false, length = 10)
    private String chave;

    @Column(name = "rodada", nullable = false)
    private Integer rodada;

    @Column(name = "nome_rodada", nullable = false, length = 60)
    private String nomeRodada;

    @Column(name = "ordem", nullable = false)
    private Integer ordem;

    @Column(name = "codigo_jogo", nullable = false, length = 20)
    private String codigoJogo;

    @Column(name = "equipe1_id")
    private Long equipe1Id;

    @Column(name = "equipe1_nome", length = 120)
    private String equipe1Nome;

    @Column(name = "equipe1_seed")
    private Integer equipe1Seed;

    @Column(name = "equipe2_id")
    private Long equipe2Id;

    @Column(name = "equipe2_nome", length = 120)
    private String equipe2Nome;

    @Column(name = "equipe2_seed")
    private Integer equipe2Seed;

    @Column(name = "bye", nullable = false)
    private boolean bye;

    @Column(name = "gerado_em", nullable = false)
    private OffsetDateTime geradoEm;

    public ChaveamentoPartida() {
    }

    public ChaveamentoPartida(
            String chave,
            Integer rodada,
            String nomeRodada,
            Integer ordem,
            String codigoJogo,
            Long equipe1Id,
            String equipe1Nome,
            Integer equipe1Seed,
            Long equipe2Id,
            String equipe2Nome,
            Integer equipe2Seed,
            boolean bye,
            OffsetDateTime geradoEm
    ) {
        this.chave = chave;
        this.rodada = rodada;
        this.nomeRodada = nomeRodada;
        this.ordem = ordem;
        this.codigoJogo = codigoJogo;
        this.equipe1Id = equipe1Id;
        this.equipe1Nome = equipe1Nome;
        this.equipe1Seed = equipe1Seed;
        this.equipe2Id = equipe2Id;
        this.equipe2Nome = equipe2Nome;
        this.equipe2Seed = equipe2Seed;
        this.bye = bye;
        this.geradoEm = geradoEm;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getChave() {
        return chave;
    }

    public void setChave(String chave) {
        this.chave = chave;
    }

    public Integer getRodada() {
        return rodada;
    }

    public void setRodada(Integer rodada) {
        this.rodada = rodada;
    }

    public String getNomeRodada() {
        return nomeRodada;
    }

    public void setNomeRodada(String nomeRodada) {
        this.nomeRodada = nomeRodada;
    }

    public Integer getOrdem() {
        return ordem;
    }

    public void setOrdem(Integer ordem) {
        this.ordem = ordem;
    }

    public String getCodigoJogo() {
        return codigoJogo;
    }

    public void setCodigoJogo(String codigoJogo) {
        this.codigoJogo = codigoJogo;
    }

    public Long getEquipe1Id() {
        return equipe1Id;
    }

    public void setEquipe1Id(Long equipe1Id) {
        this.equipe1Id = equipe1Id;
    }

    public String getEquipe1Nome() {
        return equipe1Nome;
    }

    public void setEquipe1Nome(String equipe1Nome) {
        this.equipe1Nome = equipe1Nome;
    }

    public Integer getEquipe1Seed() {
        return equipe1Seed;
    }

    public void setEquipe1Seed(Integer equipe1Seed) {
        this.equipe1Seed = equipe1Seed;
    }

    public Long getEquipe2Id() {
        return equipe2Id;
    }

    public void setEquipe2Id(Long equipe2Id) {
        this.equipe2Id = equipe2Id;
    }

    public String getEquipe2Nome() {
        return equipe2Nome;
    }

    public void setEquipe2Nome(String equipe2Nome) {
        this.equipe2Nome = equipe2Nome;
    }

    public Integer getEquipe2Seed() {
        return equipe2Seed;
    }

    public void setEquipe2Seed(Integer equipe2Seed) {
        this.equipe2Seed = equipe2Seed;
    }

    public boolean isBye() {
        return bye;
    }

    public void setBye(boolean bye) {
        this.bye = bye;
    }

    public OffsetDateTime getGeradoEm() {
        return geradoEm;
    }

    public void setGeradoEm(OffsetDateTime geradoEm) {
        this.geradoEm = geradoEm;
    }
}
