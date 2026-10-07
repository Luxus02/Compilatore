package symbolTable;

/**
 * Descrittore del tipo di un'espressione o di un nodo dell'AST.
 *
 * Usato dal TypeCheckingVisitor per rappresentare il tipo risultante
 * della visita di un nodo. Le possibili alternative sono:
 *  - INT, FLOAT : tipi concreti di un'espressione
 *  - VOID       : tipo di dichiarazioni e istruzioni (nessun valore)
 *  - ERROR      : errore semantico, con un messaggio associato
 *
 * @author Kevin Kolaveri, 20049523
 */
public class TypeDescriptor {

    /**
     * Alternativa del tipo.
     */
    public enum TypeKind {
        INT,
        FLOAT,
        VOID,
        ERROR
    }

    private TypeKind kind;
    private String errorMsg;

    /**
     * Costruttore per INT, FLOAT, VOID.
     *
     * @param kind il tipo
     */
    public TypeDescriptor(TypeKind kind) {
        this.kind = kind;
    }

    /**
     * Costruttore per ERROR: imposta automaticamente kind = ERROR.
     *
     * @param errorMsg il messaggio di errore
     */
    public TypeDescriptor(String errorMsg) {
        this.errorMsg = errorMsg;
        this.kind = TypeKind.ERROR;
    }

    public TypeKind getKind() {
        return kind;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public boolean isError() {
        return kind == TypeKind.ERROR;
    }

    /**
     * Verifica se questo tipo è compatibile con un altro.
     *
     * Regole di compatibilità di ac:
     *  - ERROR non è compatibile con nulla.
     *  - Due tipi uguali sono sempre compatibili.
     *  - INT e FLOAT sono compatibili solo nel verso FLOAT -> INT,
     *    cioè un INT può essere promosso a FLOAT.
     *
     * @param other l'altro tipo
     * @return true se this è compatibile con other
     */
    public boolean isCompatible(TypeDescriptor other) {
        if (this.kind == TypeKind.ERROR || other.kind == TypeKind.ERROR) {
            return false;
        } else if (this.kind == other.kind) {
            return true;
        } else if (this.kind == TypeKind.FLOAT && other.kind == TypeKind.INT) {
            return true; // promozione INT -> FLOAT
        }
        return false;
    }

    /**
     * Combina due tipi in un'operazione binaria.
     *
     * Regole:
     *  - se uno dei due è ERROR, propaga l'errore
     *  - se almeno uno è FLOAT, il risultato è FLOAT
     *  - altrimenti (entrambi INT), il risultato è INT
     *
     * @param other l'altro tipo
     * @return il TypeDescriptor del risultato
     */
    public TypeDescriptor combine(TypeDescriptor other) {
        if (this.kind == TypeKind.ERROR) {
            return this;
        } else if (other.kind == TypeKind.ERROR) {
            return other;
        } else if (this.kind == TypeKind.FLOAT || other.kind == TypeKind.FLOAT) {
            return new TypeDescriptor(TypeKind.FLOAT);
        }
        return new TypeDescriptor(TypeKind.INT);
    }
}



