package ru.nsu;


/**
 * Control types.
 */
public enum ControlType {
    ASSIGNMENT("Задание", false, false),
    TEST_WORK("Контрольная", false, false),
    COLLOQUIUM("Коллоквиум", false, false),
    EXAM("Экзамен", true, true),
    DIFF_CREDIT("Дифференцированный зачет", true, true),
    CREDIT("Зачет", false, false),
    PRACTICE_REPORT("Защита отчета по практике", true, true),
    THESIS_DEFENSE("Защита ВКР", true, false);

    private final String title;
    private final boolean numericGrade;
    private final boolean inDiplomaAppendix;

    /**
     * Control type constructor.
     */
    ControlType(String title, boolean numericGrade, boolean inDiplomaAppendix) {
        this.title = title;
        this.numericGrade = numericGrade;
        this.inDiplomaAppendix = inDiplomaAppendix;
    }

    /**
     * Get type title.
     *
     * @return title
     */
    public String title() {
        return title;
    }


    /**
     * Is grade numeric?
     *
     * @return true/false
     */
    public boolean isNumericGrade() {
        return numericGrade;
    }

    /**
     * Is must be in diploma?
     *
     * @return true/false
     */
    public boolean isInDiplomaAppendix() {
        return inDiplomaAppendix;
    }
}
