package _x3play.main.exception;

public class EquipeNotFoundException extends RuntimeException {

    public EquipeNotFoundException(Long id) {
        super("Equipe com id " + id + " não encontrada.");
    }
}
