import org.junit.jupiter.api.Test;
import org.sonar.java.checks.ReturnOfBooleanExpressionsCheck;
import org.sonar.java.checks.verifier.CheckVerifier;

class GradeRuleTest {
    @Test
    void originalHasOneRedundantBranch() {
        // The verifier matches the finding to the line marked Noncompliant.
        CheckVerifier.newVerifier()
            .onFile("../tests/GradeTest.java")
            .withCheck(new ReturnOfBooleanExpressionsCheck())
            .verifyIssues();
    }

    @Test
    void fixedCodeHasNoRedundantBranch() {
        CheckVerifier.newVerifier()
            .onFile("../src/Grade.java")
            .withCheck(new ReturnOfBooleanExpressionsCheck())
            .verifyNoIssues();
    }
}
