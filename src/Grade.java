public final class Grade {
    private Grade() {}

    public static boolean passes(int score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("score must be between 0 and 100");
        }
        return score >= 60;
    }
}
