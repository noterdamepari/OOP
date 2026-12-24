package ru.nsu;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class MarkdownTest {

    @Test
    void testTextAndFormatting() {
        assertEquals("plain", new Text("plain").toString());
        assertEquals("**bold**", new Text.Bold("bold").toString());
        assertEquals("*italic*", new Text.Italic("italic").toString());
        assertEquals("~~strike~~", new Text.Strike("strike").toString());
        assertEquals("`code`", new Text.Code("code").toString());

        assertEquals(new Text("abc"), new Text("abc"));
        assertEquals(new Text.Bold("abc"), new Text.Bold("abc"));
        assertNotEquals(new Text("abc"), new Text.Bold("abc"));
        assertNotEquals(new Text.Bold("abc"), new Text.Italic("abc"));
        assertEquals(new Text.Bold("abc").hashCode(), new Text.Bold("abc").hashCode());
    }

    @Test
    void testHeader() {
        assertEquals("# Title", new Header(1, "Title").toString());
        assertEquals("### **Sub**", new Header(3, new Text.Bold("Sub")).toString());
        assertEquals("# Min", new Header(0, "Min").toString());
        assertEquals("###### Max", new Header(10, "Max").toString());

        assertEquals(new Header(2, "Same"), new Header(2, new Text("Same")));
        assertNotEquals(new Header(1, "Same"), new Header(2, "Same"));
    }

    @Test
    void testLinkAndImage() {
        Link link = new Link("Google", "https://google.com");
        assertEquals("[Google](https://google.com)", link.toString());
        assertEquals(link, new Link("Google", "https://google.com"));
        assertNotEquals(link, new Link("Yandex", "https://ya.ru"));

        Image image = new Image("Logo", "logo.png");
        assertEquals("![Logo](logo.png)", image.toString());
        assertEquals(image, new Image("Logo", "logo.png"));
        assertNotEquals(image, link);
    }

    @Test
    void testTask() {
        Task todo = new Task(false, "Write tests");
        Task done = new Task(true, "Design classes");

        assertEquals("- [ ] Write tests", todo.toString());
        assertEquals("- [x] Design classes", done.toString());
        assertEquals(todo, new Task(false, new Text("Write tests")));
        assertNotEquals(todo, done);
    }

    @Test
    void testQuote() {
        Quote quote = new Quote.Builder()
                .addLine("First line")
                .addLine(new Text.Italic("Second line"))
                .build();

        assertEquals("> First line\n> *Second line*", quote.toString());

        Quote multiline = new Quote.Builder()
                .addLine("Line A\nLine B")
                .build();
        assertEquals("> Line A\n> Line B", multiline.toString());

        Quote same = new Quote.Builder()
                .addLine("First line")
                .addLine(new Text.Italic("Second line"))
                .build();
        assertEquals(quote, same);
        assertEquals(quote.hashCode(), same.hashCode());
    }

    @Test
    void testCodeBlock() {
        CodeBlock javaCode = new CodeBlock.Builder()
                .withLanguage("java")
                .addLine("int x = 1;")
                .addLine("System.out.println(x);")
                .build();

        String expected = """
                ```java
                int x = 1;
                System.out.println(x);
                ```""";
        assertEquals(expected, javaCode.toString());

        CodeBlock plainCode = new CodeBlock.Builder()
                .addLine("hello")
                .build();
        assertEquals("```\nhello\n```", plainCode.toString());
        assertNotEquals(javaCode, plainCode);
    }

    @Test
    void testList() {
        MdList unordered = new MdList.Builder()
                .addItem("One")
                .addItem(new Text.Bold("Two"))
                .build();
        assertEquals("- One\n- **Two**", unordered.toString());

        MdList ordered = new MdList.Builder()
                .ordered(true)
                .addItem("First")
                .addItem("Second")
                .build();
        assertEquals("1. First\n2. Second", ordered.toString());

        assertNotEquals(unordered, ordered);
    }

    @Test
    void testTableFromExample() {
        Table table = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random")
                .addRow(1, new Text.Bold("8"))
                .addRow(2, 2)
                .addRow(3, 3)
                .addRow(4, new Text.Bold("6"))
                .addRow(5, 3)
                .build();

        String expected = """
                | Index | Random |
                | -----:| ------ |
                |     1 | **8**  |
                |     2 | 2      |
                |     3 | 3      |
                |     4 | **6**  |
                |     5 | 3      |""";

        assertEquals(expected, table.toString());
    }

    @Test
    void testTableRowLimitCenterAlignAndEquality() {
        Table t1 = new Table.Builder()
                .withAlignments(Table.ALIGN_CENTER)
                .withRowLimit(2)
                .addRow("Col")
                .addRow("A")
                .addRow("Ignored")
                .build();

        String expected = """
                | Col |
                |:---:|
                |  A  |""";
        assertEquals(expected, t1.toString());

        Table t2 = new Table.Builder()
                .withAlignments(Table.ALIGN_CENTER)
                .addRow("Col")
                .addRow("A")
                .build();

        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());
        assertEquals("", new Table.Builder().build().toString());
    }
}
