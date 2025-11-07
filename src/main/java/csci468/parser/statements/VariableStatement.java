package csci468.parser.statements;

import csci468.bytecode.ByteCodeGenerator;
import csci468.eval.CatscriptRuntime;
import csci468.parser.CatscriptType;
import csci468.parser.ParseElement;
import csci468.parser.ParseErrorKind;
import csci468.parser.SymbolTable;
import csci468.parser.expressions.ComparisonExpression;
import csci468.parser.expressions.Expression;
import csci468.parser.expressions.TypeLiteral;

import java.util.ArrayList;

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

    //equality_expression = comparison_expression { ("!=" | "==") comparison_expression };
    //
    //comparison_expression = additive_expression { (">" | ">=" | "<" | "<=" ) additive_expression };
    //
    //additive_expression = factor_expression { ("+" | "-" ) factor_expression };
    //
    //factor_expression = unary_expression { ("/" | "*" | "%") unary_expression };
    //
    //unary_expression = ( "not" | "-" ) unary_expression | index_expression;
    //
    //index_expression = primary_expression { '[' expression ']' }
    //
    //primary_expression = IDENTIFIER | STRING | INTEGER | "true" | "false" | "null"|
    //                     list_literal | function_call | "(", expression, ")"
    //
    //list_literal = '[', expression,  { ',', expression } ']';
    //
    //function_call = IDENTIFIER, '(', argument_list , ')'
    //
    //argument_list = [ expression , { ',' , expression } ]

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
            }else if(!explicitType.isAssignableFrom(expression.getType())){
                addError(ParseErrorKind.INCOMPATIBLE_TYPES);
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
        super.compile(code);
    }
}

