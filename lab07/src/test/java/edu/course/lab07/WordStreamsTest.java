package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WordStreamsTest {
    @Test
    void sortsUppercaseWordsByLengthThenAlphabeticallyWithoutChangingInput() {
        List<String> words = new ArrayList<>(List.of("java", "", "git", "maven", "api"));
        List<String> original = List.copyOf(words);

        List<String> result = new WordStreams().sortedUppercase(words);

        assertEquals(List.of("API", "GIT", "JAVA", "MAVEN"), result);
        assertEquals(original, words);
    }
}
