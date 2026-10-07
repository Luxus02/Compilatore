package ast;

import visitor.IVisitor;

/**
 * Rappresenta una costante letterale (intera o float).
 * Esempi: "5", "3.14", "0."
 *
 * @author Kevin Kolaveri, 20049523
 */
public class NodeConst extends NodeExpr {

    private String value;   // valore come stringa (es. "5", "3.14")
    private LangType type;  // INT o FLOAT

    /**
     * @param value valore testuale della costante
     * @param type  tipo della costante (INT o FLOAT)
     */
    public NodeConst(String value, LangType type) {
        this.value = value;
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public LangType getType() {
        return type;
    }

    @Override
    public String toString() {
        return value;
    }

    @Override
    public void accept(IVisitor visitor) {
        visitor.visit(this);
    }
}
