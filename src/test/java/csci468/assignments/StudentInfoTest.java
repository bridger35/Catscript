package csci468.assignments;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

public class StudentInfoTest {

    @Test
    void verifyStudentInfoIsCorrect() throws IOException {
        String fileInfo = Files.readString(Path.of("meta/student.json"));
        Pattern email = Pattern.compile("\".*@.*\\..*\"");
        assertAll("valid student.json",
                () -> assertFalse(fileInfo.contains("<Your First Name>"), "Please put your first name in meta/student.json"),
                () -> assertFalse(fileInfo.contains("<Your Last Name>"), "Please put your last name in meta/student.json"),
                () -> assertFalse(fileInfo.contains("<Your NetId>"), "Please put your net id in meta/student.json"),
                () -> assertTrue(email.matcher(fileInfo).find(), "Please put a valid email in meta/student.json"));
    }

}
