import com.example.xlsxnumberservice.service.XlsxNumberFinder;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class XlsxNumberFinderFixtureTest {

    private final XlsxNumberFinder finder = new XlsxNumberFinder();

    private Path fixture(String name) throws URISyntaxException {
        return Path.of(getClass().getResource("/fixtures/" + name).toURI());
    }

    @Test
    void simpleFixture_returnsCorrectNthValues() throws Exception {
        Path file = fixture("simple.xlsx");
        assertEquals(1, finder.findNthMinimum(file, 1));
        assertEquals(2, finder.findNthMinimum(file, 2));
        assertEquals(5, finder.findNthMinimum(file, 3));
    }

    @Test
    void mixedFixture_ignoresNonNumeric() throws Exception {
        Path file = fixture("mixed.xlsx");
        assertEquals(8, finder.findNthMinimum(file, 2));
    }

    @Test
    void multiSheetsFixture_readsAllSheets() throws Exception {
        Path file = fixture("multi-sheets.xlsx");
        assertEquals(50, finder.findNthMinimum(file, 3));
    }
}