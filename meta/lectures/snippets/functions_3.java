function_declaration = 'function', IDENTIFIER, '(', parameter_list, ')' +
        [ ':' + type_expression ], '{',  { statement },  '}';

statement = for_statement |
while_statement |
if_statement |
print_statement |
variable_statement |
assignment_statement |
return_statement |
function_call_statement;

parameter_list = [ parameter, {',' parameter } ];

parameter = IDENTIFIER [ , ':', type_expression ];

type_expression = 'int' | 'string' | 'bool' | 'object' | 'list' [, '<' , type_expression, '>']