package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.eval.ExpandoArray;
import csci468.parser.CatscriptType;
import csci468.parser.ParseElement;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.parser.expressions.ComparisonExpression;
import csci468.parser.expressions.Expression;
import csci468.parser.expressions.TypeLiteral;

import java.util.ArrayList;
import java.util.List;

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
        expression.validate(symbolTable);
        if (symbolTable.hasSymbol(variableName)) {
            addError(ParseErrorKind.DUPLICATE_NAME, variableName);
        } else {
            // TODO if there is an explicit type, ensure it is correct
            //  if not, infer the type from the right hand side expression
            if(explicitType == null){
                type = expression.getType();
                explicitType = expression.getType();
            }else {
                if(!explicitType.isAssignableFrom(expression.getType())) {
                    addError(ParseErrorKind.INCOMPATIBLE_TYPES);
                }

            }
            if(type == null){
                type = explicitType;
            }


            symbolTable.registerSymbol(variableName, type);
        }
    }

    //==============================================================
    // Implementation
    //==============================================================
    @Override
    public void execute(CatscriptRuntime runtime) {
        Object exp = expression.evaluate(runtime);
        runtime.setValue(variableName,exp);
    }

    @Override
    public void transpile(StringBuilder javascript) {
        javascript.append("var ").append(variableName).append("=");
        expression.transpile(javascript);
        javascript.append(";");
    }

    @Override
    public void compile(ByteCodeGenerator code) {
        if(isGlobal()) {
            code.aLoad(0);
            expression.compile(code);
            code.box(getType());
            code.createField(variableName,getType().getJavaType());
            if(expression.getType().isPrimitive() && explicitType == CatscriptType.OBJECT) {
                code.invokeStatic(Integer.class, "valueOf", List.of(int.class), Integer.class);
            }
            code.putField(variableName);
        }else {
            System.out.println(getType());
            int slot = 0;
            if (getType() == CatscriptType.INT) {
                slot = code.createSlot(variableName, int.class);
            } else if (getType() == CatscriptType.BOOLEAN) {
                slot = code.createSlot(variableName, boolean.class);
            } else if(getType().toString().contains("list")) {
                slot = code.createSlot(variableName, ExpandoArray.class);
            }else{
                slot = code.createSlot(variableName, Object.class);
            }

            expression.compile(code);
            if(!explicitType.isPrimitive()) {
                code.box(explicitType);
            }

            if (explicitType.isPrimitive()) {

                code.iStore(slot);
            } else {
                if(expression.getType().isPrimitive()) {
                    code.invokeStatic(Integer.class, "valueOf", List.of(int.class), Integer.class);
                }
                code.aStore(slot);
            }
        }
    }
}

