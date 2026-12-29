public final class GradeTest {
    private GradeTest() {}

    private static boolean before(int score) {
        if (score >= 60) { // Noncompliant
            return true;
        } else {
            return false;
        }
    }

    public static void main(String[] args) {
        for (int score = 0; score <= 100; score++) {
            if (Grade.passes(score) != before(score)) {
                throw new AssertionError("Changed result for " + score);
            }
        }
        for (int score : new int[]{-1, 101}) {
            try {
                Grade.passes(score);
                throw new AssertionError("Accepted invalid score " + score);
            } catch (IllegalArgumentException expected) {
                // Both out-of-range values must be rejected.
            }
        }
        System.out.println("101 valid scores and 2 invalid scores passed");
    }
}
