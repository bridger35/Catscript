package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.parser.expressions.Expression;
import csci468.parser.expressions.TypeLiteral;

public class VariableStatement extends Statement {
    private Expression expression;
    private String variableName;
    private CatscriptType explicitType;
    private CatscriptType type;
    private TypeLiteral typeLiteral;

    public Expression getExpression() {
        return expression;
    }

    public void setExpression(Expression parseExpression) {
        this.expression = addChild(parseExpression);
    }

    public String getVariableName() {
        return variableName;
    }

    public void setVariableName(String variableName) {
        this.variableName = variableName;
    }

    public boolean isGlobal() {
        return getParent() instanceof CatScriptProgram;
    }

    public CatscriptType getExplicitType() {
        return explicitType;
    }

    public void setExplicitType(CatscriptType explicitType) {
        this.explicitType = explicitType;
    }

    public void setTypeLiteral(TypeLiteral typeLiteral) {
        setExplicitType(typeLiteral.getType());
        this.typeLiteral = addChild(typeLiteral);
    }

    public CatscriptType getType() {
        return type;
    }

    @Override
    public void validate(SymbolTable symbolTable) {
        //TODO: Validate expression
        if (symbolTable.hasSymbol(variableName)) {
            addError(ParseErrorKind.DUPLICATE_NAME, variableName);
        } else {
            // TODO if there is an explicit type, ensure it is correct
            //  if not, infer the type from the right hand side expression
            symbolTable.registerSymbol(variableName, type);
        }
    }

    //==============================================================
    // Implementation
    //==============================================================
    @Override
    public void execute(CatscriptRuntime runtime) {
        super.execute(runtime);
    }

    @Override
    public void transpile(StringBuilder javascript) {
        javascript.append("var ").append(variableName).append("=");
        expression.transpile(javascript);
        javascript.append(";");
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        super.compile(code);
    }
}

