package csci468.assignments;

import csci468.parser.CatScriptParserStatementsTestErrors;
import csci468.parser.CatscriptParserStatementsTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/**
 * Statement Parsing Checkpoint
 */
@Suite
@SelectClasses({
        CatscriptParserStatementsTest.class,
        CatScriptParserStatementsTestErrors.class
})
public class ProjectCheckpoint3 {
}
