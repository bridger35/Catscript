package csci468.assignments;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

public class Capstone {

    @Test
    void verifyFilesAreInPlace() throws IOException {
        assertAll("Capstone Files Are Generated",
                () -> assertTrue(Path.of("capstone/portfolio/capstone.pdf").toFile().exists(),
                        "capstone/portfolio/capstone.pdf not found!  Did you run csci468.capstone.GenCapstone?"),
                () -> assertTrue(Path.of("capstone/portfolio/source.zip").toFile().exists(),
                        "capstone/portfolio/source.zip not found!  Did you run csci468.capstone.GenCapstone?"));
    }

}
