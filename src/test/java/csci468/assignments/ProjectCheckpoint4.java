package csci468.assignments;

import csci468.parser.*;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/**
 * Semantic Validation Checkpoint
 */
@Suite
@SelectClasses({
        CatscriptParserSymbolCheckingTest.class,
        CatscriptParserTypeCheckingTest.class,
        CatscriptTypeTest.class,
        CatscriptParserErrorsTest.class,
        CatscriptParserValidateTest.class})
public class ProjectCheckpoint4 {
}
