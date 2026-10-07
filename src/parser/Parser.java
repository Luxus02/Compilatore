package parser;

import scanner.Scanner;
import token.Token;
import token.TokenType;
import ast.*;
import exceptions.*;

/**
 * Parser a discesa ricorsiva per il linguaggio ac.
 *
 * Implementa la grammatica LL(1) ottenuta dalle trasformazioni
 * presentate nelle slide. Per ogni non terminale della grammatica
 * esiste un metodo privato parseXxx().
 *
 * L'input è fornito dallo Scanner; il metodo pubblico parse() restituisce
 * il NodeProgram (radice dell'AST) se il programma è sintatticamente
 * corretto, altrimenti lancia SyntacticException.
 *
 * Il Parser non gestisce direttamente LexicalException: la cattura
 * e la incapsula in SyntacticException, così i suoi metodi dichiarano
 * solo SyntacticException nella clausola throws.
 *
 * @author Kevin Kolaveri, 20049523
 */
public class Parser {

    private Scanner scanner;

    /**
     * Crea un Parser che legge i token dallo Scanner indicato.
     *
     * @param scanner lo Scanner da cui leggere i token
     */
    public Parser(Scanner scanner) {
        this.scanner = scanner;
    }

    // ============================================================
    // METODO PUBBLICO
    // ============================================================

    /**
     * Avvia il parsing del programma sorgente.
     *
     * @return la radice dell'AST (NodeProgram)
     * @throws SyntacticException se l'input non è sintatticamente corretto
     */
    public NodeProgram parse() throws SyntacticException {
        return parsePrg();
    }

    // ============================================================
    // METODO HELPER: match
    // ============================================================

    /**
     * Verifica che il prossimo token sia del tipo atteso e lo consuma.
     * Se il tipo non corrisponde, lancia SyntacticException con un
     * messaggio che indica tipo atteso, tipo trovato e riga.
     *
     * Eventuali LexicalException sollevate da peekToken/nextToken
     * vengono incapsulate in SyntacticException.
     *
     * @param expected il tipo di token atteso
     * @return il token consumato
     * @throws SyntacticException se il token non corrisponde o se
     *                            si verifica un errore lessicale
     */
    private Token match(TokenType expected) throws SyntacticException {
        try {
            Token tk = scanner.peekToken();
            if (tk.getType() == expected) {
                return scanner.nextToken();
            }
            throw new SyntacticException("Atteso " + expected + ", trovato " + tk.getType() + " alla riga " + tk.getLine());
        } catch (LexicalException e) {
            throw new SyntacticException("Errore lessicale", e);
        }
    }

    // ============================================================
    // METODI DI PARSING (uno per ogni non terminale)
    // ============================================================

    /**
     * Prg → DSs $
     *
     * @return il NodeProgram costruito da parseDSs
     * @throws SyntacticException se non si incontra EOF alla fine
     */
    private NodeProgram parsePrg() throws SyntacticException {
        NodeProgram program = parseDSs();
        match(TokenType.EOF);
        return program;
    }

    /**
     * DSs → Dcl DSs | Stm DSs | ε
     *
     * Itera su dichiarazioni e istruzioni fino a EOF, aggiungendole
     * allo stesso NodeProgram (per preservare l'ordine del sorgente).
     *
     * @return il NodeProgram contenente dichiarazioni e istruzioni
     * @throws SyntacticException in caso di errore lessicale
     */
    private NodeProgram parseDSs() throws SyntacticException {
        NodeProgram program = new NodeProgram();
        try {
            Token tk = scanner.peekToken();
            while (tk.getType() != TokenType.EOF) {
                if (tk.getType() == TokenType.TYINT || tk.getType() == TokenType.TYFLOAT) {
                    program.addDecSt(parseDcl());
                } else if (tk.getType() == TokenType.ID || tk.getType() == TokenType.PRINT) {
                    program.addDecSt(parseStm());
                } else {
                    break;  // caso ε
                }
                tk = scanner.peekToken();
            }
        } catch (LexicalException e) {
            throw new SyntacticException("Errore lessicale", e);
        }
        return program;
    }

    /**
     * Dcl → Ty id DclP
     * DclP → ; | = Exp ;
     *
     * @return il NodeDecl costruito
     * @throws SyntacticException se il tipo non è valido o manca
     *                            l'identificatore/il terminatore
     */
    private NodeDecl parseDcl() throws SyntacticException {
        try {
            Token typeToken = scanner.peekToken();
            LangType type;
            if (typeToken.getType() == TokenType.TYINT) {
                type = LangType.INT;
            } else if (typeToken.getType() == TokenType.TYFLOAT) {
                type = LangType.FLOAT;
            } else {
                throw new SyntacticException("Atteso tipo (int/float), trovato " + typeToken.getType() + " alla riga " + typeToken.getLine());
            }

            match(typeToken.getType());
            Token idToken = match(TokenType.ID);
            NodeId id = new NodeId(idToken.getValue());

            Token next = scanner.peekToken();
            NodeExpr init = null;
            if (next.getType() == TokenType.ASSIGN) {
                match(TokenType.ASSIGN);
                init = parseExp();
                match(TokenType.SEMI);
            } else {
                match(TokenType.SEMI);
            }

            return new NodeDecl(id, type, init);
        } catch (LexicalException e) {
            throw new SyntacticException("Errore lessicale", e);
        }
    }

    /**
     * Stm → id Op Exp ; | print id ;
     *
     * Riconosce le due possibili istruzioni (assegnamento o print).
     * Nel caso di operatore composto (+=, -=, *=, /=) effettua il
     * desugaring in un assegnamento semplice: x op= y diventa x = x op y.
     *
     * @return il NodeStm costruito (NodeAssign o NodePrint)
     * @throws SyntacticException se l'istruzione non è valida
     */
    private NodeStm parseStm() throws SyntacticException {
        try {
            Token tk = scanner.peekToken();
            if (tk.getType() == TokenType.PRINT) {
                match(TokenType.PRINT);
                Token idToken = match(TokenType.ID);
                match(TokenType.SEMI);
                return new NodePrint(new NodeId(idToken.getValue()));
            } else {
                Token idToken = match(TokenType.ID);
                NodeId id = new NodeId(idToken.getValue());
                Token opToken = scanner.peekToken();
                if (opToken.getType() == TokenType.ASSIGN) {
                    match(TokenType.ASSIGN);
                    NodeExpr expr = parseExp();
                    match(TokenType.SEMI);
                    return new NodeAssign(id, expr);
                } else if (opToken.getType() == TokenType.OP_ASSIGN) {
                    String op = match(TokenType.OP_ASSIGN).getValue();
                    NodeExpr right = parseExp();
                    match(TokenType.SEMI);

                    // Desugaring: x op= y  ->  x = x op y
                    NodeDeref leftDeref = new NodeDeref(id);
                    LangOper oper;
                    switch (op) {
                        case "+=":
                            oper = LangOper.PLUS;
                            break;
                        case "-=":
                            oper = LangOper.MINUS;
                            break;
                        case "*=":
                            oper = LangOper.TIMES;
                            break;
                        case "/=":
                            oper = LangOper.DIVIDE;
                            break;
                        default:
                            throw new SyntacticException("Operatore composto non riconosciuto: " + op);
                    }
                    NodeBinOp binOp = new NodeBinOp(leftDeref, right, oper);
                    return new NodeAssign(id, binOp);
                } else {
                    throw new SyntacticException("Atteso = o +=/ -=/ *=/ /=, trovato " + opToken.getType() + " alla riga " + opToken.getLine());
                }
            }

        } catch (LexicalException e) {
            throw new SyntacticException("Errore lessicale", e);
        }
    }

    /**
     * Exp → Tr ExpP
     *
     * @return l'espressione parsata
     * @throws SyntacticException in caso di errore sintattico
     */
    private NodeExpr parseExp() throws SyntacticException {
        NodeExpr left = parseTr();
        return parseExpP(left);
    }

    /**
     * ExpP → + Tr ExpP | - Tr ExpP | ε
     *
     * Gestisce la ricorsione sinistra per l'associatività a sinistra
     * di + e - (es. a + b + c viene interpretato come (a + b) + c).
     *
     * @param left il valore già parsato a sinistra
     * @return l'espressione risultante (o left nel caso ε)
     * @throws SyntacticException in caso di errore sintattico
     */
    private NodeExpr parseExpP(NodeExpr left) throws SyntacticException {
        try {
            Token tk = scanner.peekToken();
            if (tk.getType() == TokenType.PLUS) {
                match(TokenType.PLUS);
                NodeExpr right = parseTr();
                NodeExpr bin = new NodeBinOp(left, right, LangOper.PLUS);
                return parseExpP(bin);
            } else if (tk.getType() == TokenType.MINUS) {
                match(TokenType.MINUS);
                NodeExpr right = parseTr();
                NodeExpr bin = new NodeBinOp(left, right, LangOper.MINUS);
                return parseExpP(bin);
            }
            return left;
        } catch (LexicalException e) {
            throw new SyntacticException("Errore lessicale", e);
        }
    }

    /**
     * Tr → Val TrP
     *
     * @return l'espressione parsata
     * @throws SyntacticException in caso di errore sintattico
     */
    private NodeExpr parseTr() throws SyntacticException {
        NodeExpr left = parseVal();
        return parseTrP(left);
    }

    /**
     * TrP → * Val TrP | / Val TrP | ε
     *
     * Gestisce la ricorsione sinistra per l'associatività a sinistra
     * di * e / (es. a * b * c viene interpretato come (a * b) * c).
     *
     * @param left il valore già parsato a sinistra
     * @return l'espressione risultante (o left nel caso ε)
     * @throws SyntacticException in caso di errore sintattico
     */
    private NodeExpr parseTrP(NodeExpr left) throws SyntacticException {
        try {
            Token tk = scanner.peekToken();
            if (tk.getType() == TokenType.TIMES) {
                match(TokenType.TIMES);
                NodeExpr right = parseVal();
                NodeBinOp bin = new NodeBinOp(left, right, LangOper.TIMES);
                return parseTrP(bin);
            } else if (tk.getType() == TokenType.DIVIDE) {
                match(TokenType.DIVIDE);
                NodeExpr right = parseVal();
                NodeBinOp bin = new NodeBinOp(left, right, LangOper.DIVIDE);
                return parseTrP(bin);
            }
            return left;
        } catch (LexicalException e) {
            throw new SyntacticException("Errore lessicale", e);
        }
    }

    /**
     * Val → intVal | floatVal | id
     *
     * @return il NodeExpr costruito (NodeConst o NodeDeref)
     * @throws SyntacticException se il token corrente non è un valore valido
     */
    private NodeExpr parseVal() throws SyntacticException {
        try {
            Token tk = scanner.peekToken();
            if (tk.getType() == TokenType.INT) {
                String value = match(TokenType.INT).getValue();
                return new NodeConst(value, LangType.INT);
            } else if (tk.getType() == TokenType.FLOAT) {
                String value = match(TokenType.FLOAT).getValue();
                return new NodeConst(value, LangType.FLOAT);
            } else if (tk.getType() == TokenType.ID) {
                String id = match(TokenType.ID).getValue();
                return new NodeDeref(new NodeId(id));
            }
            throw new SyntacticException("Atteso numero o identificatore, trovato " + tk.getType() + " alla riga " + tk.getLine());
        } catch (LexicalException e) {
            throw new SyntacticException("Errore lessicale", e);
        }
    }
}





