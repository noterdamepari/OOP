package ru.nsu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GradeBookTest {

    private static RecordEntry e(int sem, String subject, ControlType type, Grade grade) {
        return new RecordEntry(sem, subject, type, grade);
    }

    private static GradeBook book(StudyForm form, int semester, int planned, RecordEntry... entries) {
        GradeBook gb = new GradeBook("Иванов Иван", form, semester, planned);
        for (RecordEntry entry : entries) {
            gb.addEntry(entry);
        }
        return gb;
    }


    @Test
    void validEntries() {
        new RecordEntry(1, "Матан", ControlType.EXAM, Grade.EXCELLENT);
        new RecordEntry(1, "Физика", ControlType.CREDIT, Grade.PASSED);
        new RecordEntry(1, "Физика", ControlType.CREDIT, Grade.FAILED);
    }

    @Test
    void invalidSemester() {
        assertThrows(IllegalArgumentException.class,
                () -> new RecordEntry(0, "Матан", ControlType.EXAM, Grade.EXCELLENT));
        assertThrows(IllegalArgumentException.class,
                () -> new RecordEntry(9, "Матан", ControlType.EXAM, Grade.EXCELLENT));
        GradeBook gb = book(StudyForm.PAID, 3, 10);
    }

    @Test
    void blankOrNullSubject() {
        assertThrows(IllegalArgumentException.class,
                () -> new RecordEntry(1, null, ControlType.EXAM, Grade.EXCELLENT));
        assertThrows(IllegalArgumentException.class,
                () -> new RecordEntry(1, "  ", ControlType.EXAM, Grade.EXCELLENT));
    }

    @Test
    void nullTypeOrGrade() {
        assertThrows(IllegalArgumentException.class,
                () -> new RecordEntry(1, "Матан", null, Grade.EXCELLENT));
        assertThrows(IllegalArgumentException.class,
                () -> new RecordEntry(1, "Матан", ControlType.EXAM, null));
    }

    @Test
    void numericTypeRejectsPassFail() {
        assertThrows(IllegalArgumentException.class,
                () -> new RecordEntry(1, "Матан", ControlType.EXAM, Grade.PASSED));
    }

    @Test
    void nonNumericTypeRejectsNumericGrade() {
        assertThrows(IllegalArgumentException.class,
                () -> new RecordEntry(1, "Физика", ControlType.CREDIT, Grade.EXCELLENT));
    }

    @Test
    void constructorValidation() {
        assertThrows(NullPointerException.class,
                () -> new GradeBook(null, StudyForm.BUDGET, 1, 10));
        assertThrows(NullPointerException.class,
                () -> new GradeBook("A", null, 1, 10));
        assertThrows(IllegalArgumentException.class,
                () -> new GradeBook("A", StudyForm.BUDGET, 0, 10));
        assertThrows(IllegalArgumentException.class,
                () -> new GradeBook("A", StudyForm.BUDGET, 9, 10));
    }

    @Test
    void gettersAndSetters() {
        GradeBook gb = book(StudyForm.PAID, 3, 10);
        assertEquals("Иванов Иван", gb.getStudentName());
        assertEquals(StudyForm.PAID, gb.getStudyForm());
        assertEquals(3, gb.getCurrentSemester());

        gb.setStudyForm(StudyForm.BUDGET);
        gb.setCurrentSemester(4);
        assertEquals(StudyForm.BUDGET, gb.getStudyForm());
        assertEquals(4, gb.getCurrentSemester());
    }

    @Test
    void addEntryFromFutureSemesterFails() {
        GradeBook gb = book(StudyForm.BUDGET, 2, 10);
        assertThrows(IllegalArgumentException.class,
                () -> gb.addEntry(e(3, "Матан", ControlType.EXAM, Grade.EXCELLENT)));
    }

    @Test
    void addEntryCurrentSemesterOk() {
        GradeBook gb = book(StudyForm.BUDGET, 2, 10);
        gb.addEntry(e(2, "Матан", ControlType.EXAM, Grade.EXCELLENT));
        assertEquals(1, gb.getEntries().size());
    }

    @Test
    void addNullEntryFails() {
        GradeBook gb = book(StudyForm.BUDGET, 2, 10);
        assertThrows(NullPointerException.class, () -> gb.addEntry(null));
    }

    @Test
    void entriesListIsUnmodifiable() {
        GradeBook gb = book(StudyForm.BUDGET, 2, 10,
                e(1, "Матан", ControlType.EXAM, Grade.EXCELLENT));
        assertThrows(UnsupportedOperationException.class,
                () -> gb.getEntries().add(e(1, "X", ControlType.EXAM, Grade.GOOD)));
    }

    @Test
    void emptyBookGivesZero() {
        assertEquals(0.0, book(StudyForm.BUDGET, 1, 10).averageGrade());
    }

    @Test
    void onlyNonNumericGivesZero() {
        GradeBook gb = book(StudyForm.BUDGET, 1, 10,
                e(1, "Физика", ControlType.CREDIT, Grade.PASSED));
        assertEquals(0.0, gb.averageGrade());
    }

    @Test
    void averagesOnlyNumericGrades() {
        GradeBook gb = book(StudyForm.BUDGET, 1, 10,
                e(1, "Матан", ControlType.EXAM, Grade.EXCELLENT),
                e(1, "Алгебра", ControlType.EXAM, Grade.GOOD),
                e(1, "Физика", ControlType.CREDIT, Grade.PASSED));
        assertEquals(4.5, gb.averageGrade(), 1e-9);
    }

    @Test
    void budgetStudentCannotTransfer() {
        GradeBook gb = book(StudyForm.BUDGET, 3, 10,
                e(1, "Матан", ControlType.EXAM, Grade.EXCELLENT),
                e(2, "Матан", ControlType.EXAM, Grade.EXCELLENT));
        assertFalse(gb.canTransferToBudget());
    }

    @Test
    void lessThanTwoExamSessions() {
        assertFalse(book(StudyForm.PAID, 3, 10).canTransferToBudget());
        assertFalse(book(StudyForm.PAID, 3, 10,
                e(1, "Матан", ControlType.EXAM, Grade.EXCELLENT)).canTransferToBudget());
    }

    @Test
    void creditsDoNotCountAsExamSession() {
        GradeBook gb = book(StudyForm.PAID, 3, 10,
                e(1, "Матан", ControlType.EXAM, Grade.EXCELLENT),
                e(2, "Физика", ControlType.CREDIT, Grade.PASSED));
        assertFalse(gb.canTransferToBudget());
    }

    @Test
    void twoGoodSessionsAllowTransfer() {
        GradeBook gb = book(StudyForm.PAID, 3, 10,
                e(1, "Матан", ControlType.EXAM, Grade.EXCELLENT),
                e(2, "Матан", ControlType.EXAM, Grade.GOOD),
                e(2, "Физика", ControlType.CREDIT, Grade.PASSED));
        assertTrue(gb.canTransferToBudget());
    }

    @Test
    void satisfactoryExamBlocksTransfer() {
        GradeBook gb = book(StudyForm.PAID, 3, 10,
                e(1, "Матан", ControlType.EXAM, Grade.EXCELLENT),
                e(2, "Матан", ControlType.EXAM, Grade.SATISFACTORY));
        assertFalse(gb.canTransferToBudget());
    }

    @Test
    void failedExamBlocksTransfer() {
        GradeBook gb = book(StudyForm.PAID, 3, 10,
                e(1, "Матан", ControlType.EXAM, Grade.EXCELLENT),
                e(2, "Матан", ControlType.EXAM, Grade.UNSATISFACTORY));
        assertFalse(gb.canTransferToBudget());
    }

    @Test
    void onlyLastTwoSessionsAreConsidered() {
        GradeBook gb = book(StudyForm.PAID, 4, 10,
                e(1, "Матан", ControlType.EXAM, Grade.SATISFACTORY),
                e(2, "Матан", ControlType.EXAM, Grade.EXCELLENT),
                e(3, "Матан", ControlType.EXAM, Grade.GOOD));
        assertTrue(gb.canTransferToBudget());
    }

    @Test
    void satisfactoryFinalGradeBlocks() {
        GradeBook gb = book(StudyForm.BUDGET, 8, 4,
                e(1, "A", ControlType.EXAM, Grade.EXCELLENT),
                e(1, "B", ControlType.EXAM, Grade.EXCELLENT),
                e(1, "C", ControlType.EXAM, Grade.EXCELLENT),
                e(1, "D", ControlType.EXAM, Grade.SATISFACTORY));
        assertFalse(gb.canGetRedDiploma());
    }

    @Test
    void failedFinalGradeBlocks() {
        GradeBook gb = book(StudyForm.BUDGET, 8, 4,
                e(1, "A", ControlType.EXAM, Grade.EXCELLENT),
                e(1, "B", ControlType.EXAM, Grade.UNSATISFACTORY));
        assertFalse(gb.canGetRedDiploma());
    }

    @Test
    void retakeOverridesEarlierBadGrade() {
        GradeBook gb = book(StudyForm.BUDGET, 8, 1,
                e(1, "A", ControlType.EXAM, Grade.SATISFACTORY),
                e(2, "A", ControlType.EXAM, Grade.EXCELLENT));
        assertTrue(gb.canGetRedDiploma());
    }

    @Test
    void exactly75PercentIsEnough() {
        GradeBook gb = book(StudyForm.BUDGET, 8, 4,
                e(1, "A", ControlType.EXAM, Grade.EXCELLENT),
                e(1, "B", ControlType.EXAM, Grade.EXCELLENT),
                e(1, "C", ControlType.DIFF_CREDIT, Grade.EXCELLENT),
                e(1, "D", ControlType.EXAM, Grade.GOOD));
        assertTrue(gb.canGetRedDiploma());
    }

    @Test
    void remainingSubjectsCanStillReachThreshold() {
        GradeBook ok = book(StudyForm.BUDGET, 5, 4,
                e(1, "A", ControlType.EXAM, Grade.GOOD));
        assertTrue(ok.canGetRedDiploma());

        GradeBook bad = book(StudyForm.BUDGET, 5, 4,
                e(1, "A", ControlType.EXAM, Grade.GOOD),
                e(1, "B", ControlType.EXAM, Grade.GOOD));
        assertFalse(bad.canGetRedDiploma());
    }

    @Test
    void thesisMustBeExcellent() {
        GradeBook good = book(StudyForm.BUDGET, 8, 1,
                e(1, "A", ControlType.EXAM, Grade.EXCELLENT),
                e(8, "ВКР", ControlType.THESIS_DEFENSE, Grade.GOOD));
        assertFalse(good.canGetRedDiploma());

        GradeBook excellent = book(StudyForm.BUDGET, 8, 1,
                e(1, "A", ControlType.EXAM, Grade.EXCELLENT),
                e(8, "ВКР", ControlType.THESIS_DEFENSE, Grade.EXCELLENT));
        assertTrue(excellent.canGetRedDiploma());
    }


    @Test
    void nonAppendixControlTypesAreIgnored() {
        GradeBook gb = book(StudyForm.BUDGET, 8, 1,
                e(1, "A", ControlType.EXAM, Grade.EXCELLENT),
                e(1, "A", ControlType.CREDIT, Grade.FAILED),
                e(1, "A", ControlType.TEST_WORK, Grade.FAILED));
        assertTrue(gb.canGetRedDiploma());
    }

    @Test
    void practiceReportCountsInAppendix() {
        GradeBook gb = book(StudyForm.BUDGET, 8, 1,
                e(6, "Практика", ControlType.PRACTICE_REPORT, Grade.SATISFACTORY));
        assertFalse(gb.canGetRedDiploma());
    }


    @Test
    void paidStudentCannot() {
        GradeBook gb = book(StudyForm.PAID, 3, 10,
                e(2, "Матан", ControlType.EXAM, Grade.EXCELLENT));
        assertFalse(gb.canIncreaseScholarShip());
    }

    @Test
    void allExcellent() {
        GradeBook gb = book(StudyForm.BUDGET, 3, 10,
                e(2, "Матан", ControlType.EXAM, Grade.EXCELLENT),
                e(2, "Алгебра", ControlType.DIFF_CREDIT, Grade.EXCELLENT));
        assertTrue(gb.canIncreaseScholarShip());
    }

    @Test
    void exactlyHalfExcellentIsEnough() {
        GradeBook gb = book(StudyForm.BUDGET, 3, 10,
                e(2, "Матан", ControlType.EXAM, Grade.EXCELLENT),
                e(2, "Алгебра", ControlType.EXAM, Grade.GOOD));
        assertTrue(gb.canIncreaseScholarShip());
    }

    @Test
    void satisfactoryBlocks() {
        GradeBook gb = book(StudyForm.BUDGET, 3, 10,
                e(2, "Матан", ControlType.EXAM, Grade.EXCELLENT),
                e(2, "Алгебра", ControlType.EXAM, Grade.EXCELLENT),
                e(2, "Физика", ControlType.EXAM, Grade.SATISFACTORY));
        assertFalse(gb.canIncreaseScholarShip());
    }

    @Test
    void onlyCreditsMeansNoGradedEntries() {
        GradeBook gb = book(StudyForm.BUDGET, 3, 10,
                e(2, "Физика", ControlType.CREDIT, Grade.PASSED));
        assertFalse(gb.canIncreaseScholarShip());
    }

    @Test
    void passedCreditsDoNotAffectShare() {
        GradeBook gb = book(StudyForm.BUDGET, 3, 10,
                e(2, "Матан", ControlType.EXAM, Grade.EXCELLENT),
                e(2, "Физика", ControlType.CREDIT, Grade.PASSED),
                e(2, "Химия", ControlType.CREDIT, Grade.PASSED));
        assertTrue(gb.canIncreaseScholarShip());
    }

    @Test
    void otherControlTypesAreIgnored() {
        GradeBook gb = book(StudyForm.BUDGET, 3, 10,
                e(2, "Матан", ControlType.EXAM, Grade.EXCELLENT),
                e(2, "Матан", ControlType.TEST_WORK, Grade.FAILED),
                e(2, "Матан", ControlType.COLLOQUIUM, Grade.FAILED));
        assertTrue(gb.canIncreaseScholarShip());
    }

    @Test
    void onlyPreviousSemesterIsConsidered() {
        GradeBook gb = book(StudyForm.BUDGET, 3, 10,
                e(1, "Матан", ControlType.EXAM, Grade.SATISFACTORY),
                e(2, "Матан", ControlType.EXAM, Grade.EXCELLENT),
                e(3, "Алгебра", ControlType.EXAM, Grade.SATISFACTORY));
        assertTrue(gb.canIncreaseScholarShip());
    }
}
