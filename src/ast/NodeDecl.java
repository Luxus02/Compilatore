package ast;

import visitor.IVisitor;

/**
 * Rappresenta una dichiarazione di variabile, con o senza inizializzazione.
 * Esempi: "int x;"  oppure  "float y = 3.14;"
 *
 * @author Kevin Kolaveri, 20049523
 */
public class NodeDecl extends NodeDecSt {

    private NodeId id;
    private LangType type;
    private NodeExpr init; // null se non c'è inizializzazione

    /**
     * Costruttore completo: dichiarazione con inizializzazione.
     *
     * @param id   identificatore dichiarato
     * @param type tipo della variabile (INT o FLOAT)
     * @param init espressione di inizializzazione
     */
    public NodeDecl(NodeId id, LangType type, NodeExpr init) {
        this.id = id;
        this.type = type;
        this.init = init;
    }

    /**
     * Costruttore per dichiarazione senza inizializzazione.
     *
     * @param id   identificatore dichiarato
     * @param type tipo della variabile
     */
    public NodeDecl(NodeId id, LangType type) {
        this(id, type, null);
    }

    public NodeId getId() {
        return id;
    }

    public LangType getType() {
        return type;
    }

    public NodeExpr getInit() {
        return init;
    }

    /**
     * Restituisce una rappresentazione leggibile della dichiarazione,
     * utile per il debug e per i test. Esempi: "int x;" o "float y = 3.14;"
     */
    @Override
    public String toString() {
        if (init == null) {
            return type.toString().toLowerCase() + " " + id + ";";
        }
        return type.toString().toLowerCase() + " " + id + " = " + init + ";";
    }

    @Override
    public void accept(IVisitor visitor) {
        visitor.visit(this);
    }
}