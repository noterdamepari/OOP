package ru.nsu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class MarkdownTest {

    @Test
    void testTextAndFormatting() {
        Text plain = new Text("hello");
        assertEquals("hello", plain.toString());
        Text bold = new Text.Bold("hello");
        assertEquals("**hello**", bold.toString());
        Text italic = new Text.Italic("hello");
        assertEquals("*hello*", italic.toString());
        Text strike = new Text.Strike("hello");
        assertEquals("~~hello~~", strike.toString());
        Text code = new Text.Code("hello");
        assertEquals("`hello`", code.toString());


        assertEquals(plain, plain);
        assertEquals(plain, new Text("hello"));
        assertNotEquals(plain, null);
        assertNotEquals(plain, "hello");
        assertNotEquals(plain, new Text("other"));
        assertNotEquals(plain, bold);
        assertNotEquals(bold, italic);
        assertNotEquals(strike, code);

        assertEquals(bold, new Text.Bold("hello"));
        assertEquals(bold.hashCode(), new Text.Bold("hello").hashCode());
        assertNotEquals(plain.hashCode(), bold.hashCode());
    }

    @Test
    void testHeader() {
        Header h1 = new Header(1, "Title");
        Header h3 = new Header(3, new Text.Bold("Sub"));
        assertEquals("# Title", h1.toString());
        assertEquals("### **Sub**", h3.toString());
        assertEquals("# Min", new Header(-5, "Min").toString());
        assertEquals("###### Max", new Header(99, "Max").toString());

        assertEquals(h1, h1);
        assertEquals(h1, new Header(1, new Text("Title")));
        assertEquals(h1.hashCode(), new Header(1, new Text("Title")).hashCode());
        assertNotEquals(h1, null);
        assertNotEquals(h1, new Text("Title"));
        assertNotEquals(h1, new Header(2, "Title"));
        assertNotEquals(h1, new Header(1, "Other"));
    }

    @Test
    void testLink() {
        Link link = new Link("Google", "https://google.com");
        assertEquals("[Google](https://google.com)", link.toString());

        assertEquals(link, link);
        assertEquals(link, new Link("Google", "https://google.com"));
        assertEquals(link.hashCode(), new Link("Google", "https://google.com").hashCode());
        assertNotEquals(link, null);
        assertNotEquals(link, new Text("Google"));
        assertNotEquals(link, new Link("Other", "https://google.com"));
        assertNotEquals(link, new Link("Google", "https://ya.ru"));
    }

    @Test
    void testImage() {
        Image image = new Image("Logo", "logo.png");
        assertEquals("![Logo](logo.png)", image.toString());

        assertEquals(image, image);
        assertEquals(image, new Image("Logo", "logo.png"));
        assertEquals(image.hashCode(), new Image("Logo", "logo.png").hashCode());
        assertNotEquals(image, null);
        assertNotEquals(image, new Link("Logo", "logo.png"));
        assertNotEquals(image, new Image("Banner", "logo.png"));
        assertNotEquals(image, new Image("Logo", "other.png"));
    }

    @Test
    void testTask() {
        Task todo = new Task(false, "Write tests");
        Task done = new Task(true, new Text.Bold("Done"));

        assertEquals("- [ ] Write tests", todo.toString());
        assertEquals("- [x] **Done**", done.toString());

        assertEquals(todo, todo);
        assertEquals(todo, new Task(false, new Text("Write tests")));
        assertEquals(todo.hashCode(), new Task(false, new Text("Write tests")).hashCode());
        assertNotEquals(todo, null);
        assertNotEquals(todo, new Text("Write tests"));
        assertNotEquals(todo, new Task(true, "Write tests"));
        assertNotEquals(todo, new Task(false, "Other"));
    }

    @Test
    void testQuote() {
        Quote empty = new Quote.Builder().build();
        assertEquals("", empty.toString());

        Quote quote = new Quote.Builder()
                .addLine("First")
                .addLine(new Text.Italic("Second\nThird"))
                .build();
        assertEquals("> First\n> *Second\n> Third*", quote.toString());

        Quote singleLine = new Quote.Builder().addLine("A\nB").build();
        assertEquals("> A\n> B", singleLine.toString());

        Quote same = new Quote.Builder()
                .addLine("First")
                .addLine(new Text.Italic("Second\nThird"))
                .build();
        assertEquals(quote, quote);
        assertEquals(quote, same);
        assertEquals(quote.hashCode(), same.hashCode());
        assertNotEquals(quote, null);
        assertNotEquals(quote, new Text("First"));
        assertNotEquals(quote, empty);
    }

    @Test
    void testCodeBlock() {
        CodeBlock empty = new CodeBlock.Builder().build();
        assertEquals("```\n\n```", empty.toString());

        CodeBlock javaCode = new CodeBlock.Builder()
                .withLanguage("java")
                .addLine("int x = 1;")
                .addLine("x++;")
                .build();
        assertEquals("```java\nint x = 1;\nx++;\n```", javaCode.toString());

        CodeBlock plain = new CodeBlock.Builder().addLine("hello").build();
        assertEquals("```\nhello\n```", plain.toString());

        assertEquals(javaCode, javaCode);
        assertEquals(javaCode, new CodeBlock.Builder()
                .withLanguage("java")
                .addLine("int x = 1;")
                .addLine("x++;")
                .build());
        assertEquals(javaCode.hashCode(), new CodeBlock.Builder()
                .withLanguage("java")
                .addLine("int x = 1;")
                .addLine("x++;")
                .build().hashCode());
        assertNotEquals(javaCode, null);
        assertNotEquals(javaCode, new Text("code"));
        assertNotEquals(javaCode, new CodeBlock.Builder()
                .withLanguage("python")
                .addLine("int x = 1;")
                .addLine("x++;")
                .build());
        assertNotEquals(javaCode, new CodeBlock.Builder()
                .withLanguage("java")
                .addLine("int y = 2;")
                .build());
    }

    @Test
    void testMdList() {
        MdList empty = new MdList.Builder().build();
        assertEquals("", empty.toString());

        MdList single = new MdList.Builder().addItem("Only").build();
        assertEquals("- Only", single.toString());

        MdList unordered = new MdList.Builder()
                .ordered(false)
                .addItem("One")
                .addItem(new Text.Bold("Two"))
                .build();
        assertEquals("- One\n- **Two**", unordered.toString());

        MdList ordered = new MdList.Builder()
                .ordered(true)
                .addItem("One")
                .addItem(new Text.Bold("Two"))
                .build();
        assertEquals("1. One\n2. **Two**", ordered.toString());

        assertEquals(unordered, unordered);
        assertEquals(unordered, new MdList.Builder()
                .addItem("One")
                .addItem(new Text.Bold("Two"))
                .build());
        assertNotEquals(unordered, null);
        assertNotEquals(unordered, new Text("One"));
        assertNotEquals(unordered, ordered);
        assertNotEquals(unordered, single);
        assertEquals(ordered.hashCode(), new MdList.Builder()
                .ordered(true)
                .addItem("One")
                .addItem(new Text.Bold("Two"))
                .build().hashCode());
    }

    @Test
    void testTable() {
        assertEquals("", new Table.Builder().build().toString());
        assertEquals("", new Table.Builder().withRowLimit(0).addRow("A").build().toString());

        Table example = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT, Table.ALIGN_LEFT)
                .withRowLimit(8)
                .addRow("Index", "Random")
                .addRow(1, new Text.Bold("8"))
                .addRow(2, 2)
                .build();
        String expectedExample = """
                | Index | Random |
                | -----:| ------ |
                |     1 | **8**  |
                |     2 | 2      |""";
        assertEquals(expectedExample, example.toString());

        Table centered = new Table.Builder()
                .withAlignments(Table.ALIGN_CENTER)
                .addRow("Title")
                .addRow("AB")
                .build();
        assertEquals("| Title |\n|:-----:|\n|  AB   |", centered.toString());

        Table uneven = new Table.Builder()
                .withAlignments(Table.ALIGN_LEFT)
                .addRow("A", "B")
                .addRow("1")
                .build();
        String expectedUneven = """
                | A | B |
                | - | - |
                | 1 |   |""";
        assertEquals(expectedUneven, uneven.toString());

        Table.Builder tooManyCols = new Table.Builder().addRow("A", "B");
        assertThrows(IllegalArgumentException.class, () -> tooManyCols.addRow("1", "2", "extra"));

        Table emptyCell = new Table.Builder()
                .addRow("")
                .addRow("")
                .build();
        assertEquals("|  |\n| - |\n|  |", emptyCell.toString());

        Table.Builder reusableBuilder = new Table.Builder()
                .withAlignments(Table.ALIGN_LEFT)
                .addRow("H");
        Table t1 = reusableBuilder.build();
        reusableBuilder.addRow("Data");
        Table t2 = reusableBuilder.build();
        assertEquals("| H |\n| - |", t1.toString());
        assertNotEquals(t1, t2);

        Table sameAsT1 = new Table.Builder()
                .withAlignments(Table.ALIGN_LEFT)
                .addRow("H")
                .build();
        Table diffAlign = new Table.Builder()
                .withAlignments(Table.ALIGN_RIGHT)
                .addRow("H")
                .build();

        assertEquals(t1, t1);
        assertEquals(t1, sameAsT1);
        assertEquals(t1.hashCode(), sameAsT1.hashCode());
        assertNotEquals(t1, null);
        assertNotEquals(t1, new Text("H"));
        assertNotEquals(t1, diffAlign);
    }
}
