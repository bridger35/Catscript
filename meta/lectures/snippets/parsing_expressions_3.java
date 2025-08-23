expression -> literal | unary | binary | grouping ;

literal -> NUMBER | STRING | "true" | "false" | "nil" ;
grouping -> NUMBER | STRING | "true" | "false" | "nil" ;
unary -> ( "-" | "!" ) expression ;
binary -> expression operator expression ;
operator -> "==" | "!=" | "<" | "<=" | "<=" | ">" | ">="
            | "+" | "-" | "*" | "/" ;
            
        /*---->   6 / 3 - 1    <----*/
