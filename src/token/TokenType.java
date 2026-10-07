package token;

/**
 * Enumerazione dei tipi di token riconosciuti dallo Scanner.
 *
 * Categorie:
 *  - Keyword:        TYINT, TYFLOAT, PRINT
 *  - Identificatori: ID
 *  - Letterali:      INT, FLOAT
 *  - Operatori:      PLUS, MINUS, TIMES, DIVIDE, ASSIGN, OP_ASSIGN
 *  - Delimitatori:   SEMI
 *  - Fine input:     EOF
 */
public enum TokenType {
    // Keyword
    TYINT,
    TYFLOAT,
    PRINT,

    // Identificatori
    ID,

    // Letterali
    INT,
    FLOAT,

    // Operatori
    PLUS,
    MINUS,
    TIMES,
    DIVIDE,
    ASSIGN,      // =
    OP_ASSIGN,   // +=, -=, *=, /=

    // Delimitatori
    SEMI,        // ;

    // Fine input
    EOF;
}
