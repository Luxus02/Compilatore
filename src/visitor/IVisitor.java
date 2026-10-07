package visitor;

import ast.*;

/**
 * Interfaccia del Visitor Pattern applicato all'AST.
 *
 * Definisce un metodo visit() per ogni nodo concreto dell'AST.
 * Le classi che implementano questa interfaccia realizzano
 * diverse analisi sull'AST:
 *  - TypeCheckingVisitor: analisi semantica (type checking)
 *  - CodeGeneratorVisitor: generazione del codice dc
 *
 * Il double dispatch è realizzato dai nodi concreti, che chiamano
 * visitor.visit(this) nel loro metodo accept().
 *
 * @author Kevin Kolaveri, 20049523
 */
public interface IVisitor {

    void visit(NodeProgram node);

    void visit(NodeDecl node);

    void visit(NodeAssign node);

    void visit(NodePrint node);

    void visit(NodeBinOp node);

    void visit(NodeDeref node);

    void visit(NodeConst node);
}