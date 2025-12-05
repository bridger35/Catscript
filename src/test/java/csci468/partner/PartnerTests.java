package csci468.partner;

import csci468.CatscriptTestBase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PartnerTests extends CatscriptTestBase  {

    @Test
    void ifElseBranchesCorrectly() {
        assertEquals("small\n", executeProgram("""
      var x = 3
      if (x > 10) {
        print("big")
      } else {
        print("small")
      }
      """));
    }
    @Test
    void forLoopSumEvaluatesCorrectly() {
        assertEquals("6\n", executeProgram("""
      var nums = [1, 2, 3]
      var total = 0
      for (n in nums) {
        total = total + n
      }
      print(total)
    """));
    }
    @Test
    void variableScopingWorksInFunctions() {
        assertEquals("7\n", executeProgram("""
        var x = 2
        function addTwo() : int {
            var y = 5
            return x + y
        }
        print(addTwo())
        """));
    }




}
