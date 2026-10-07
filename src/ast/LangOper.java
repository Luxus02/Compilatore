package ast;

/**
 * Enumerazione degli operatori binari del linguaggio ac.
 *
 * Oltre ai 4 operatori standard (+ - * /), include DIV_FLOAT per
 * rappresentare la divisione tra float, che richiede precisione 5
 * nel linguaggio target dc.
 *
 * @author Kevin Kolaveri, 20049523
 */
public enum LangOper {
    PLUS,
    MINUS,
    TIMES,
    DIVIDE,
    DIV_FLOAT   // divisione float (precisione 5 in dc)
}
