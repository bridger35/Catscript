package csci468.assignments;

import csci468.parser.CatScriptParserExpressionsTestErrors;
import csci468.parser.CatscriptParserExpressionsTest;
import csci468.tokenizer.CatScriptTokenizerTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/**
 * Expression Parsing Checkpoint
 */
@Suite
@SelectClasses({
        CatscriptParserExpressionsTest.class,
        CatScriptParserExpressionsTestErrors.class
})
public class ProjectCheckpoint2 {
}
