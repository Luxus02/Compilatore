package token;

/**
 * Rappresenta un token prodotto dall'analisi lessicale.
 * Un token è la più piccola unità significativa del linguaggio ac:
 * contiene il tipo (TokenType), la riga in cui appare e, se applicabile,
 * il valore testuale (es. nome di un identificatore, cifre di un numero).
 */
public class Token {

    private final TokenType type;   // tipo del token (es. ID, INT, PLUS)
    private final int line;         // riga del file in cui appare il token
    private final String value;     // valore testuale (null per keyword/operatori)

    /**
     * Costruttore completo: usato per token che hanno un valore
     * (ID, INT, FLOAT, OP_ASSIGN).
     */
    public Token(TokenType type, int line, String value) {
        this.type = type;
        this.line = line;
        this.value = value;
    }

    /**
     * Costruttore semplificato: usato per token che NON hanno un valore
     * (keyword, operatori singoli, delimitatori, EOF).
     * Delega al costruttore completo passando value = null.
     */
    public Token(TokenType type, int line) {
        this(type, line, null);
    }

    public TokenType getType() {
        return type;
    }

    public int getLine() {
        return line;
    }

    public String getValue() {
        return value;
    }

    /**
     * Restituisce una rappresentazione testuale del token nel formato
     * richiesto dalla specifica del corso:
     *   - <TIPO,r:riga>            per token senza valore
     *   - <TIPO,r:riga,valore>     per token con valore
     * Esempio: <ID,r:1,temp> oppure <SEMI,r:3>
     */
    @Override
    public String toString() {
        if (value == null) {
            return "<" + type + ",r:" + line + ">";
        }
        return "<" + type + ",r:" + line + "," + value + ">";
    }
}