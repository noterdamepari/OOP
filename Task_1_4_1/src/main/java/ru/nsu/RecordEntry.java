package ru.nsu;


/**
 * Record.
 */
public record RecordEntry(int semester, String subject, ControlType type, Grade grade) {

    /**
     * Record constructor.
     */
    public RecordEntry {
        if (semester < 1 || semester > 8) {
            throw new IllegalArgumentException("Semester must be from 1 to 8");
        }
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException("Blank subject");
        }
        if (type == null || grade == null) {
            throw new IllegalArgumentException("type/grade cannot be null");
        }
        if (type.isNumericGrade() != grade.isNumeric()
                && !(!type.isNumericGrade() && (grade == Grade.PASSED || grade == Grade.FAILED))) {
            throw new IllegalArgumentException("Illegal grade " + grade + " for " + type.title());
        }
    }
}
