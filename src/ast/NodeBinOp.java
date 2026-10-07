package ast;

import visitor.IVisitor;

/**
 * Rappresenta un'operazione binaria tra due espressioni: "left op right".
 *
 * L'operatore può essere modificato durante il type checking: quando
 * l'operatore è DIVIDE e almeno un operando è FLOAT, viene cambiato
 * in DIV_FLOAT (per generare la divisione con precisione 5 in dc).
 *
 * @author Kevin Kolaveri, 20049523
 */
public class NodeBinOp extends NodeExpr {

    private NodeExpr left;
    private NodeExpr right;
    private LangOper op;

    /**
     * @param left  espressione sinistra
     * @param right espressione destra
     * @param op    operatore binario
     */
    public NodeBinOp(NodeExpr left, NodeExpr right, LangOper op) {
        this.left = left;
        this.right = right;
        this.op = op;
    }

    public NodeExpr getLeft() {
        return left;
    }

    public NodeExpr getRight() {
        return right;
    }

    public LangOper getOp() {
        return op;
    }

    /**
     * Modifica l'operatore. Usato dal TypeCheckingVisitor per
     * trasformare DIVIDE in DIV_FLOAT quando serve.
     *
     * @param op il nuovo operatore
     */
    public void setOp(LangOper op) {
        this.op = op;
    }

    /**
     * Restituisce "(left op right)" con l'operatore in forma simbolica,
     * utile per il debug e per i test.
     */
    @Override
    public String toString() {
        String simbolo;
        switch (op) {
            case PLUS:
                simbolo = "+";
                break;
            case MINUS:
                simbolo = "-";
                break;
            case TIMES:
                simbolo = "*";
                break;
            case DIVIDE:
            case DIV_FLOAT:
                simbolo = "/";
                break;
            default:
                simbolo = "?";
        }
        return "(" + left + " " + simbolo + " " + right + ")";
    }

    @Override
    public void accept(IVisitor visitor) {
        visitor.visit(this);
    }
}