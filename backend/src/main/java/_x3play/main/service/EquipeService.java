package _x3play.main.service;

import _x3play.main.dto.EquipeRequest;
import _x3play.main.dto.EquipeResponse;
import _x3play.main.exception.EquipeNotFoundException;
import _x3play.main.model.Equipe;
import _x3play.main.repository.EquipeRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EquipeService {

    private final EquipeRepository equipeRepository;

    public EquipeService(EquipeRepository equipeRepository) {
        this.equipeRepository = equipeRepository;
    }

    @Transactional
    public EquipeResponse criar(EquipeRequest request) {
        Equipe equipe = new Equipe(
                request.nomeTime().trim(),
                request.capitao().trim(),
                request.cidade().trim()
        );
        Equipe salva = equipeRepository.save(equipe);
        return EquipeResponse.fromEntity(salva);
    }

    @Transactional(readOnly = true)
    public List<EquipeResponse> listarTodas() {
        return equipeRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))
                .stream()
                .map(EquipeResponse::fromEntity)
                .toList();
    }

    @Transactional
    public EquipeResponse atualizar(Long id, EquipeRequest request) {
        Equipe equipe = equipeRepository.findById(id)
                .orElseThrow(() -> new EquipeNotFoundException(id));
        equipe.setNomeTime(request.nomeTime().trim());
        equipe.setCapitao(request.capitao().trim());
        equipe.setCidade(request.cidade().trim());
        Equipe atualizada = equipeRepository.save(equipe);
        return EquipeResponse.fromEntity(atualizada);
    }

    @Transactional
    public void excluir(Long id) {
        Equipe equipe = equipeRepository.findById(id)
                .orElseThrow(() -> new EquipeNotFoundException(id));
        equipeRepository.delete(equipe);
    }
}
