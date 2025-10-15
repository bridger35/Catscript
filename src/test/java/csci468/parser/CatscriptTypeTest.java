package csci468.parser;

import csci468.CatscriptTestBase;
import csci468.parser.statements.FunctionDefinitionStatement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CatscriptTypeTest extends CatscriptTestBase {

    @Test
    public void testListTypeIsMemoized() {
        CatscriptType string = CatscriptType.STRING;
        CatscriptType listOfStrings = string.getListType();
        CatscriptType listOfStrings2 = string.getListType();
        assertTrue(listOfStrings == listOfStrings2);
    }

    @Test
    public void testListToStringIsCorrect() {
        CatscriptType string = CatscriptType.STRING;

        CatscriptType listOfStrings = string.getListType();
        assertEquals("list<string>", listOfStrings.toString());

        CatscriptType listOfStringsOfStrings = listOfStrings.getListType();
        assertEquals("list<list<string>>", listOfStringsOfStrings.toString());
    }

    @Test
    public void listLiteralTypeInference() {
        FunctionDefinitionStatement funDefStmt = parseStatement("function foo() : list {return [1, 2, 3]}");
        assertEquals(CatscriptType.OBJECT.getListType(), funDefStmt.getReturnType());
    }

    @Test
    public void type404HasError() {
        ParseErrorKind error = getFirstParseErrorKind("function foo() : type404 {return [1, 2, 3]}");
        assertEquals(ParseErrorKind.BAD_TYPE_NAME, error);
    }

    @Test
    public void var404TypeHasError() {
        ParseErrorKind error = getFirstParseErrorKind("var x : type404 = 1");
        assertEquals(ParseErrorKind.BAD_TYPE_NAME, error);
    }

    @Test
    public void varVoidTypeHasError() {
        ParseErrorKind error = getFirstParseErrorKind("var x : void = 1");
        assertEquals(ParseErrorKind.BAD_TYPE_NAME, error);
    }

    @Test
    public void varNullTypeHasError() {
        ParseErrorKind error = getFirstParseErrorKind("var x : null = 1");
        assertEquals(ParseErrorKind.BAD_TYPE_NAME, error);
    }

}
