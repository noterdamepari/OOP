package ru.nsu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Gradebook class.
 */
public class GradeBook {
    private static final double RED_DIPLOM_PERCENTAGE = 0.75;
    private static final double INCREASED_SCHOLARSHIP_PERCENTAGE = 0.5;

    private final String studentName;
    private StudyForm studyForm;
    private int currentSemester;

    private final int countOfDiplomaGrades;
    private final List<RecordEntry> entries = new ArrayList<>();


    /**
     * Gradebook constructor.
     *
     * @param studentName          Student name
     * @param studyForm            Student study form
     * @param currentSemester      Current semester
     * @param countOfDiplomaGrades planned diploma grades (count)
     */
    public GradeBook(String studentName, StudyForm studyForm, int currentSemester, int countOfDiplomaGrades) {
        this.studentName = Objects.requireNonNull(studentName);
        this.studyForm = Objects.requireNonNull(studyForm);
        if (currentSemester < 1 || currentSemester > 8) {
            throw new IllegalArgumentException("Семестр 1..8");
        }
        this.currentSemester = currentSemester;
        this.countOfDiplomaGrades = countOfDiplomaGrades;
    }

    /**
     * Add new Grade.
     *
     * @param e new record value
     */
    public void addEntry(RecordEntry e) {
        if (e.semester() > currentSemester) {
            throw new IllegalArgumentException("entry semester more than current semester");
        }
        entries.add(Objects.requireNonNull(e));
    }


    /**
     * Set Current Semester.
     *
     * @param semester semester value
     */
    public void setCurrentSemester(int semester) {
        this.currentSemester = semester;
    }


    /**
     * Set Study Form.
     *
     * @param form study form value
     */
    public void setStudyForm(StudyForm form) {
        this.studyForm = form;
    }

    /**
     * Get Student Name.
     *
     * @return name
     */
    public String getStudentName() {
        return studentName;
    }

    /**
     * Get Study Form.
     *
     * @return study form value
     */
    public StudyForm getStudyForm() {
        return studyForm;
    }

    /**
     * Get Current Semester.
     *
     * @return current semester
     */
    public int getCurrentSemester() {
        return currentSemester;
    }

    /**
     * Get record entries with grades.
     *
     * @return current semester
     */
    public List<RecordEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    /**
     * Get average grade.
     *
     * @return average grade
     */
    public double averageGrade() {
        return entries.stream()
                .filter(e -> e.grade().isNumeric())
                .mapToInt(e -> e.grade().score())
                .average().orElse(0.0);
    }

    /**
     * Can change study form to budget?.
     *
     * @return true/false
     */
    public boolean canTransferToBudget() {
        if (studyForm != StudyForm.PAID) {
            return false;
        }

        List<Integer> sessions = entries.stream()
                .filter(e -> e.type() == ControlType.EXAM)
                .map(RecordEntry::semester)
                .distinct().sorted(Comparator.reverseOrder())
                .limit(2).toList();
        if (sessions.size() < 2) {
            return false;
        }

        return entries.stream()
                .filter(e -> sessions.contains(e.semester()))
                .noneMatch(e -> e.grade().isFail()
                        || (e.type() == ControlType.EXAM && e.grade() == Grade.SATISFACTORY));
    }

    private Map<String, Grade> finalDiplomaGrades() {
        Map<String, RecordEntry> last = new HashMap<>();
        for (RecordEntry e : entries) {
            if (!e.type().isInDiplomaAppendix()) {
                continue;
            }
            last.merge(e.subject(), e, (a, b) -> b.semester() >= a.semester() ? b : a);
        }
        return last.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, x -> x.getValue().grade()));
    }


    /**
     * Can get red diploma?.
     *
     * @return true/false
     */
    public boolean canGetRedDiploma() {
        Map<String, Grade> finals = finalDiplomaGrades();

        if (finals.values().stream().anyMatch(g -> g == Grade.SATISFACTORY || g.isFail())) {
            return false;
        }

        boolean thesisBad = entries.stream()
                .filter(e -> e.type() == ControlType.THESIS_DEFENSE)
                .anyMatch(e -> e.grade() != Grade.EXCELLENT);
        if (thesisBad) {
            return false;
        }

        long excellent = finals.values().stream().filter(g -> g == Grade.EXCELLENT).count();
        long remaining = Math.max(0, countOfDiplomaGrades - finals.size());
        return (excellent + remaining) >= RED_DIPLOM_PERCENTAGE * countOfDiplomaGrades;
    }

    /**
     * Can get increased scholarship?.
     *
     * @return true/false
     */
    public boolean canIncreaseScholarShip() {
        if (studyForm != StudyForm.BUDGET || currentSemester < 2) {
            return false;
        }

        List<RecordEntry> session = entries.stream()
                .filter(e -> e.semester() == currentSemester - 1)
                .filter(e -> e.type() == ControlType.EXAM || e.type() == ControlType.DIFF_CREDIT
                        || e.type() == ControlType.CREDIT)
                .toList();
        if (session.isEmpty()) {
            return false;
        }
        if (session.stream().anyMatch(e -> e.grade().isFail() || e.grade() == Grade.SATISFACTORY)) {
            return false;
        }

        List<RecordEntry> graded = session.stream().filter(e -> e.grade().isNumeric()).toList();
        if (graded.isEmpty()) {
            return false;
        }
        long excellent = graded.stream().filter(e -> e.grade() == Grade.EXCELLENT).count();
        return (double) excellent / graded.size() >= INCREASED_SCHOLARSHIP_PERCENTAGE;
    }
}
