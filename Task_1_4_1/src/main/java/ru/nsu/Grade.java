package ru.nsu;

/**
 * Grades.
 */
public enum Grade {
    EXCELLENT(5),
    GOOD(4),
    SATISFACTORY(3),
    UNSATISFACTORY(2),
    PASSED(0),
    FAILED(0);

    private final int score;

    /**
     * Grade constructor.
     */
    Grade(int score) {
        this.score = score;
    }

    /**
     * Get grade score.
     *
     * @return score
     */
    public int score() {
        return score;
    }

    /**
     * Is grade numeric?
     *
     * @return true/false
     */
    public boolean isNumeric() {
        return score > 0;
    }

    /**
     * Is grade bad?.
     *
     * @return true/false
     */
    public boolean isFail() {
        return this == UNSATISFACTORY || this == FAILED;
    }
}
