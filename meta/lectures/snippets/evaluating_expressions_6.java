@Override
public Object visitUnaryExpr(Expr.Unary expr) {
    Object right = evaluate(expr.right);
    
    switch (expr.operator.type) {
        case MINUS:
            return -(double)right;
    }
    
    //Unreachable
    return null;
}