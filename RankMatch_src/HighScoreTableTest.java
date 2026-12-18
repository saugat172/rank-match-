import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class HighScoreTableTest {
    @TempDir Path dir;

    private Path file() { return dir.resolve("scores.txt"); }

    @Test void startsEmptyWhenNoFile() {
        assertTrue(new HighScoreTable(file()).top(2).isEmpty());
    }

    @Test void entriesSortedAscending() {
        HighScoreTable t = new HighScoreTable(file());
        t.add(2, "a", 1.0);
        t.add(2, "b", 5.0);
        t.add(2, "c", 3.0);
        List<HighScoreTable.Entry> top = t.top(2);
        assertEquals("a", top.get(0).name());
        assertEquals("c", top.get(1).name());
        assertEquals("b", top.get(2).name());
    }


    @Test void onlyTopFiveReturned() {
        HighScoreTable t = new HighScoreTable(file());
        for (int i = 1; i <= 8; i++) t.add(3, "p" + i, i);
        assertEquals(5, t.top(3).size());
        assertEquals(1.0, t.top(3).get(0).score());
        assertEquals(5.0, t.top(3).get(4).score());
    }

    @Test void tablesAreSeparatePerMatchCount() {
        HighScoreTable t = new HighScoreTable(file());
        t.add(2, "two", 1.0);
        t.add(4, "four", 2.0);
        assertEquals(1, t.top(2).size());
        assertEquals(0, t.top(3).size());
        assertEquals("four", t.top(4).get(0).name());
    }

    @Test void scoresPersistAcrossInstances() {
        HighScoreTable t1 = new HighScoreTable(file());
        t1.add(2, "sam", 10.0);
        t1.add(3, "kim", 2.5);
        HighScoreTable t2 = new HighScoreTable(file());
        assertEquals("sam", t2.top(2).get(0).name());
        assertEquals(2.5, t2.top(3).get(0).score());
    }
    @Test void earlierEntryWinsTies() {
        HighScoreTable t = new HighScoreTable(file());
        t.add(2, "first", 4.0);
        t.add(2, "second", 4.0);
        assertEquals("first", t.top(2).get(0).name());
    }

    @Test void malformedLinesAreIgnored() throws IOException {
        Files.write(file(), List.of(
                "garbage",
                "2,notanumber,bob",
                "9,1.0,bad",
                "2,-3.0,invalid",
                "2,3.5,ok",
                ""));
        HighScoreTable t = new HighScoreTable(file());
        assertEquals(1, t.top(2).size());
        assertEquals("ok", t.top(2).get(0).name());
    }

    @Test void invalidMatchCountRejected() {
        HighScoreTable t = new HighScoreTable(file());
        assertThrows(IllegalArgumentException.class, () -> t.add(5, "x", 1.0));
    }

    @Test void formatShowsEmptyMessageAndNames() {
        HighScoreTable t = new HighScoreTable(file());
        t.add(2, "sam", 10.0);
        String out = t.format();
        assertTrue(out.contains("sam"));
        assertTrue(out.contains("(no scores yet)"));
    }
    @Test
    void rejectsNonFiniteScores() throws IOException {
        Files.write(file(), List.of(
                "2,NaN,bad1",
                "2,Infinity,bad2",
                "2,-Infinity,bad3",
                "2,5.0,valid"
        ));

        HighScoreTable t = new HighScoreTable(file());

        assertEquals(1, t.top(2).size());
        assertEquals("valid", t.top(2).get(0).name());
        assertEquals(5.0, t.top(2).get(0).score());
    }

    @Test
    void rejectsEmptyNamesFromFile() throws IOException {
        Files.write(file(), List.of(
                "2,10.0,",
                "2,8.0,   ",
                "2,5.0,valid"
        ));

        HighScoreTable t = new HighScoreTable(file());

        assertEquals(1, t.top(2).size());
        assertEquals("valid", t.top(2).get(0).name());
    }

    @Test
    void rejectsOverlongNamesFromFile() throws IOException {
        String invalid = "A".repeat(21);
        String valid = "B".repeat(20);

        Files.write(file(), List.of(
                "2,10.0," + invalid,
                "2,5.0," + valid
        ));

        HighScoreTable t = new HighScoreTable(file());

        assertEquals(1, t.top(2).size());
        assertEquals(valid, t.top(2).get(0).name());
    }

    @Test
    void rejectsCommaInStoredName() throws IOException {
        Files.write(file(), List.of(
                "2,10.0,Sam,Alex",
                "2,2.5,valid"
        ));

        HighScoreTable t = new HighScoreTable(file());

        assertEquals(1, t.top(2).size());
        assertEquals("valid", t.top(2).get(0).name());
        assertEquals(2.5, t.top(2).get(0).score());
    }
}
