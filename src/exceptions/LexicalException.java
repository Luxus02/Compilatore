package exceptions;

/**
 * Eccezione sollevata durante l'analisi lessicale (Scanner) quando
 * si incontra un carattere illegale, un numero malformato (es. troppe
 * cifre dopo il punto) o un errore di lettura dal file di input.
 *
 * Estende Exception (checked) perché il compilatore deve obbligare
 * i chiamanti a gestirla esplicitamente.
 */
public class LexicalException extends Exception {

    /**
     * Costruttore con solo messaggio di errore.
     * Usato per errori lessicali individuati direttamente dallo Scanner.
     *
     * @param message descrizione dell'errore (deve indicare riga e causa)
     */
    public LexicalException(String message) {
        super(message);
    }

    /**
     * Costruttore con messaggio e causa originale.
     * Usato per il "chaining" quando si incapsula un'IOException
     * o un'altra eccezione sottostante.
     *
     * @param message descrizione dell'errore
     * @param cause   eccezione originale che ha causato l'errore
     */
    public LexicalException(String message, Throwable cause) {
        super(message, cause);
    }
}