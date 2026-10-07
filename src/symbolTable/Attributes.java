package symbolTable;

import ast.LangType;

/**
 * Attributi associati a una variabile nella Symbol Table.
 *
 * Per il linguaggio ac contengono:
 *  - il tipo della variabile (INT o FLOAT)
 *  - il registro dc assegnato durante la code generation
 *
 * Il registro viene inizializzato a 0 e popolato in un secondo momento
 * dal CodeGeneratorVisitor.
 *
 * @author Kevin Kolaveri, 20049523
 */
public class Attributes {

    private LangType type;
    private char register;

    /**
     * Crea un Attributes con il tipo specificato.
     * Il registro viene inizializzato a 0 (non ancora assegnato).
     *
     * @param type il tipo della variabile (INT o FLOAT)
     */
    public Attributes(LangType type) {
        this.type = type;
        register = 0;
    }

    public LangType getType() {
        return type;
    }

    public char getRegister() {
        return register;
    }

    /**
     * Imposta il registro dc associato alla variabile.
     * Chiamato dal CodeGeneratorVisitor durante la visita delle dichiarazioni.
     *
     * @param register il registro (carattere 'a'-'z')
     */
    public void setRegister(char register) {
        this.register = register;
    }
}