package ru.nsu;

public class Main {
    public static void main(String[] args) {
        GradeBook book = new GradeBook("Иванов И.И.", StudyForm.PAID, 3, 40);
        book.addEntry(new RecordEntry(1, "Математика", ControlType.EXAM, Grade.EXCELLENT));
        book.addEntry(new RecordEntry(1, "Информатика", ControlType.DIFF_CREDIT, Grade.SATISFACTORY));
        book.addEntry(new RecordEntry(1, "Физкультура", ControlType.CREDIT, Grade.PASSED));
        book.addEntry(new RecordEntry(2, "Физика", ControlType.EXAM, Grade.GOOD));
        book.addEntry(new RecordEntry(2, "Программирование", ControlType.EXAM, Grade.EXCELLENT));
        book.addEntry(new RecordEntry(2, "История", ControlType.DIFF_CREDIT, Grade.EXCELLENT));

        System.out.printf("Средний балл: %.2f%n", book.averageGrade());
        System.out.println(book.getEntries());
        System.out.println("Перевод на бюджет: " + book.canTransferToBudget());
        System.out.println("Красный диплом возможен: " + book.canGetRedDiploma());
        System.out.println("Повышенная стипендия: " + book.canIncreaseScholarShip());

        book.setStudyForm(StudyForm.BUDGET);
        System.out.println("После перевода – повышенная стипендия: " + book.canIncreaseScholarShip());
    }
}