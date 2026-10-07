package scanner;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.PushbackReader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import exceptions.LexicalException;
import token.Token;
import token.TokenType;

/**
 * Analizzatore lessicale (Scanner) per il linguaggio ac.
 *
 * Legge il file sorgente carattere per carattere e produce la sequenza
 * di token che verrà consumata dal Parser. Riconosce:
 *  - keyword (int, float, print)
 *  - identificatori
 *  - letterali interi e float (max 5 cifre decimali dopo il punto)
 *  - operatori (+ - * / = += -= *= /=)
 *  - delimitatori (;)
 *  - EOF
 *
 * Salta automaticamente spazi, tab, newline e carriage return.
 *
 * @author Kevin Kolaveri, 20049523
 */
public class Scanner {

    // ============================================================
    // 1. CAMPI
    // ============================================================

    /** Carattere sentinella per indicare la fine del file. */
    private final char EOF = (char) -1;

    /** Riga corrente del file (inizia da 1). */
    private int line;

    /** Buffer con supporto "pushback" per rileggere un carattere. */
    private PushbackReader buffer;

    /** Token "guardato" da peekToken() ma non ancora consumato. */
    private Token nextToken;

    /** Caratteri da ignorare: spazio, tab, newline, carriage return. */
    private Set<Character> skipChars;

    /** Lettere minuscole (a-z): usate per ID e keyword. */
    private Set<Character> letters;

    /** Cifre (0-9): usate per INT e FLOAT. */
    private Set<Character> digits;

    /** Caratteri che possono iniziare un operatore o delimitatore. */
    private Set<Character> opChars;

    /** Mappa carattere singolo -> TokenType (es. '+' -> PLUS). */
    private Map<Character, TokenType> singleOpMap;

    /** Mappa keyword -> TokenType (es. "int" -> TYINT). */
    private Map<String, TokenType> keywordMap;

    // ============================================================
    // 2. COSTRUTTORE
    // ============================================================

    /**
     * Crea uno Scanner che leggerà il file indicato.
     *
     * @param fileName percorso del file sorgente ac
     * @throws FileNotFoundException se il file non esiste o non è leggibile
     */
    public Scanner(String fileName) throws FileNotFoundException {
        this.buffer = new PushbackReader(new FileReader(fileName));
        this.line = 1;
        this.nextToken = null;

        initSkipChars();
        initLetters();
        initDigits();
        initOpChars();
        initMaps();
    }

    // ============================================================
    // 3. METODI DI INIZIALIZZAZIONE
    // ============================================================

    /**
     * Inizializza l'insieme dei caratteri da ignorare durante la scansione.
     */
    private void initSkipChars() {
        skipChars = new HashSet<>();
        skipChars.add(' ');
        skipChars.add('\t');
        skipChars.add('\n');
        skipChars.add('\r');
    }

    /**
     * Inizializza l'insieme delle lettere minuscole (a-z).
     */
    private void initLetters() {
        letters = new HashSet<>();
        for (char c = 'a'; c <= 'z'; c++) {
            letters.add(c);
        }
    }

    /**
     * Inizializza l'insieme delle cifre (0-9).
     */
    private void initDigits() {
        digits = new HashSet<>();
        for (char c = '0'; c <= '9'; c++) {
            digits.add(c);
        }
    }

    /**
     * Inizializza l'insieme dei caratteri che possono essere operatori o delimitatori.
     */
    private void initOpChars() {
        opChars = new HashSet<>();
        opChars.add('+');
        opChars.add('-');
        opChars.add('*');
        opChars.add('/');
        opChars.add('=');
        opChars.add(';');
    }

    /**
     * Inizializza le mappe per operatori singoli e parole chiave.
     * Gli operatori composti (=+, ecc.) sono gestiti direttamente in scanOperator.
     */
    private void initMaps() {
        singleOpMap = new HashMap<>();
        singleOpMap.put('+', TokenType.PLUS);
        singleOpMap.put('-', TokenType.MINUS);
        singleOpMap.put('*', TokenType.TIMES);
        singleOpMap.put('/', TokenType.DIVIDE);
        singleOpMap.put('=', TokenType.ASSIGN);
        singleOpMap.put(';', TokenType.SEMI);

        keywordMap = new HashMap<>();
        keywordMap.put("int", TokenType.TYINT);
        keywordMap.put("float", TokenType.TYFLOAT);
        keywordMap.put("print", TokenType.PRINT);
    }

    // ============================================================
    // 4. LETTURA CARATTERI (basso livello)
    // ============================================================

    /**
     * Legge un carattere dal buffer consumandolo.
     * Incrementa il contatore di riga quando incontra '\n'.
     * Restituisce EOF se il file è terminato.
     *
     * @return il carattere letto, oppure EOF
     * @throws IOException in caso di errore di I/O
     */
    private char readChar() throws IOException {
        int c = buffer.read();
        if (c == -1) {
            return EOF;
        }
        if (c == '\n') {
            line++;
        }
        return (char) c;
    }

    /**
     * Guarda il prossimo carattere senza consumarlo.
     * Rilegge il carattere con unread() per lasciarlo nel buffer.
     *
     * @return il prossimo carattere, oppure EOF
     * @throws IOException in caso di errore di I/O
     */
    private char peekChar() throws IOException {
        int c = buffer.read();
        if (c == -1) {
            return EOF;
        }
        buffer.unread(c);
        return (char) c;
    }

    // ============================================================
    // 5. METODI PUBBLICI
    // ============================================================

    /**
     * Restituisce il prossimo token senza consumarlo.
     * Utile al Parser per decidere quale produzione applicare (lookahead).
     *
     * @return il prossimo token
     * @throws LexicalException in caso di errore lessicale o di I/O
     */
    public Token peekToken() throws LexicalException {
        try {
            if (nextToken == null) {
                nextToken = nextTokenInternal();
            }
            return nextToken;
        } catch (IOException e) {
            throw new LexicalException("Errore di lettura del file", e);
        }
    }

    /**
     * Restituisce il prossimo token consumandolo.
     * Se un token era già stato "guardato" con peekToken(), lo restituisce
     * senza rileggere dall'input.
     *
     * @return il prossimo token
     * @throws LexicalException in caso di errore lessicale o di I/O
     */
    public Token nextToken() throws LexicalException {
        try {
            if (nextToken != null) {
                Token tmp = nextToken;
                nextToken = null;
                return tmp;
            }
            return nextTokenInternal();
        } catch (IOException e) {
            throw new LexicalException("Errore di lettura del file", e);
        }
    }

    // ============================================================
    // 6. SCANSIONE PRINCIPALE
    // ============================================================

    /**
     * Logica principale di scansione: salta i caratteri di skip,
     * riconosce il tipo di token in base al primo carattere e
     * delega al metodo specifico (scanId, scanNumber, scanOperator).
     *
     * @return il token riconosciuto
     * @throws IOException in caso di errore di I/O
     * @throws LexicalException in caso di carattere illegale
     */
    private Token nextTokenInternal() throws IOException, LexicalException {
        char c = peekChar();

        // Salta caratteri di skip (spazi, tab, newline, CR)
        while (isSkip(c)) {
            readChar();
            c = peekChar();
        }

        // Fine del file
        if (c == EOF) {
            readChar();
            return new Token(TokenType.EOF, line);
        }

        // Identificatore o keyword
        if (isLetter(c)) {
            return scanId();
        }

        // Numero (intero o float)
        if (isDigit(c)) {
            return scanNumber();
        }

        // Operatore o delimitatore
        if (isOp(c)) {
            return scanOperator();
        }

        // Carattere non riconosciuto: consumalo e segnala errore
        char illegal = readChar();
        throw new LexicalException("Carattere illegale '" + illegal + "' alla riga " + line);
    }

    // ============================================================
    // 7. METODI DI SCANSIONE SPECIFICI
    // ============================================================

    /**
     * Scansiona un identificatore o una parola chiave.
     * Se la stringa letta è presente nella mappa delle keyword,
     * restituisce il token corrispondente; altrimenti un token ID.
     *
     * @return il token ID o keyword riconosciuto
     * @throws IOException in caso di errore di I/O
     */
    private Token scanId() throws IOException {
        StringBuilder sb = new StringBuilder();
        while (isLetterOrDigit(peekChar())) {
            sb.append(readChar());
        }
        String id = sb.toString();
        if (keywordMap.containsKey(id)) {
            return new Token(keywordMap.get(id), line);
        }
        return new Token(TokenType.ID, line, id);
    }

    /**
     * Scansiona un numero (intero o float).
     * Riconosce la sequenza di cifre; se trova un '.' seguito da al più
     * 5 cifre, produce un token FLOAT, altrimenti INT.
     * Più di 5 cifre decimali causano una LexicalException.
     *
     * @return il token INT o FLOAT
     * @throws IOException in caso di errore di I/O
     * @throws LexicalException se ci sono più di 5 cifre decimali
     */
    private Token scanNumber() throws IOException, LexicalException {
        StringBuilder sb = new StringBuilder();
        int startLine = line;

        // Parte intera
        while (isDigit(peekChar())) {
            sb.append(readChar());
        }

        // Parte decimale (opzionale)
        if (peekChar() == '.') {
            sb.append(readChar());

            int decimali = 0;
            while (isDigit(peekChar()) && decimali < 5) {
                sb.append(readChar());
                decimali++;
            }

            if (decimali == 5 && isDigit(peekChar())) {
                readChar();
                throw new LexicalException("Troppe cifre dopo il punto (max 5) alla riga " + startLine);
            }
            return new Token(TokenType.FLOAT, startLine, sb.toString());
        }

        return new Token(TokenType.INT, startLine, sb.toString());
    }

    /**
     * Scansiona un operatore o delimitatore.
     * Distingue tra operatori singoli (+, -, *, /, =, ;) e operatori
     * di assegnamento composti (+=, -=, *=, /=).
     *
     * @return il token operatore corrispondente
     * @throws IOException in caso di errore di I/O
     * @throws LexicalException se il carattere non è un operatore valido
     */
    private Token scanOperator() throws IOException, LexicalException {
        char c = readChar();
        int startLine = line;

        // Operatori che possono essere composti con '='
        if (c == '+' || c == '-' || c == '*' || c == '/') {
            if (peekChar() == '=') {
                readChar();
                return new Token(TokenType.OP_ASSIGN, startLine, c + "=");
            }
            return new Token(singleOpMap.get(c), startLine);
        }

        // Operatori singoli già nella mappa
        if (singleOpMap.containsKey(c)) {
            return new Token(singleOpMap.get(c), startLine);
        }

        throw new LexicalException("Operatore non riconosciuto '" + c + "' alla riga " + startLine);
    }

    // ============================================================
    // 8. METODI DI UTILITÀ
    // ============================================================

    /** @return true se il carattere è di skip (spazio, tab, newline, CR). */
    private boolean isSkip(char c) {
        return skipChars.contains(c);
    }

    /** @return true se il carattere è una lettera minuscola. */
    private boolean isLetter(char c) {
        return letters.contains(c);
    }

    /** @return true se il carattere è una cifra. */
    private boolean isDigit(char c) {
        return digits.contains(c);
    }

    /** @return true se il carattere è una lettera o una cifra. */
    private boolean isLetterOrDigit(char c) {
        return isLetter(c) || isDigit(c);
    }

    /** @return true se il carattere può iniziare un operatore o delimitatore. */
    private boolean isOp(char c) {
        return opChars.contains(c);
    }
}