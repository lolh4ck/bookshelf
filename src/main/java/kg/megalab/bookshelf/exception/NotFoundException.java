package kg.megalab.bookshelf.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String entity, Long id) {
        super("Не удалось найти: " + entity + " с id = " + id);
    }
}
