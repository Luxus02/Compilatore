package exceptions;

/**
 * Eccezione sollevata durante l'analisi sintattica (Parser) quando
 * l'input non rispetta la grammatica LL(1) del linguaggio ac.
 *
 * Viene utilizzata anche per incapsulare eventuali LexicalException
 * catturate durante il parsing (in modo che i metodi del Parser
 * dichiarino solo SyntacticException).
 *
 * Estende Exception (checked) per obbligare i chiamanti a gestirla.
 */
public class SyntacticException extends Exception {

    /**
     * Costruttore con solo messaggio di errore.
     * Usato per errori sintattici individuati direttamente dal Parser
     * (es. token inatteso, produzione non prevista).
     *
     * @param message descrizione dell'errore (deve indicare riga e causa)
     */
    public SyntacticException(String message) {
        super(message);
    }

    /**
     * Costruttore con messaggio e causa originale.
     * Usato per incapsulare una LexicalException sollevata durante
     * una chiamata a peekToken/nextToken, mantenendo la causa originale.
     *
     * @param message descrizione dell'errore
     * @param cause   eccezione originale (es. LexicalException)
     */
    public SyntacticException(String message, Throwable cause) {
        super(message, cause);
    }
}