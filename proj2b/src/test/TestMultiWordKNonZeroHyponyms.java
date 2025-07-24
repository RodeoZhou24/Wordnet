package test;

import browser.NgordnetQuery;
import browser.NgordnetQueryHandler;
import org.junit.jupiter.api.Test;
import main.AutograderBuddy;

import java.util.ArrayList;
import java.util.List;

import static com.google.common.truth.Truth.assertThat;

/** Tests the case where the list of words is length greater than 1, and k != 0. */
public class TestMultiWordKNonZeroHyponyms {
    // ngrams files
    public static final String VERY_SHORT_WORDS_FILE = "data/ngrams/very_short.csv";
    public static final String TOTAL_COUNTS_FILE = "data/ngrams/total_counts.csv";
    private static final String SMALL_WORDS_FILE = "data/ngrams/top_14377_words.csv";
    private static final String WORDS_FILE = "data/ngrams/top_49887_words.csv";

    // wordnet Files
    public static final String SMALL_SYNSET_FILE = "data/wordnet/synsets16.txt";
    public static final String SMALL_HYPONYM_FILE = "data/wordnet/hyponyms16.txt";
    public static final String LARGE_SYNSET_FILE = "data/wordnet/synsets.txt";
    public static final String LARGE_HYPONYM_FILE = "data/wordnet/hyponyms.txt";
    private static final String HYPONYMS_FILE_SUBSET = "data/wordnet/hyponyms1000-subgraph.txt";
    private static final String SYNSETS_FILE_SUBSET = "data/wordnet/synsets1000-subgraph.txt";

    // EECS files
    private static final String FREQUENCY_EECS_FILE = "data/ngrams/frequency-EECS.csv";
    private static final String HYPONYMS_EECS_FILE = "data/wordnet/hyponyms-EECS.txt";
    private static final String SYNSETS_EECS_FILE = "data/wordnet/synsets-EECS.txt";

    /** This is an example from the spec for large dataset.*/
    @Test
    public void testFoodAndCakeK5() {
        NgordnetQueryHandler studentHandler = AutograderBuddy.getHyponymsHandler(
                SMALL_WORDS_FILE, TOTAL_COUNTS_FILE, LARGE_SYNSET_FILE, LARGE_HYPONYM_FILE);
        List<String> words = new ArrayList<>();
        words.add("food");
        words.add("cake");

        NgordnetQuery nq = new NgordnetQuery(words, 1950, 1990, 5);
        String actual = studentHandler.handle(nq);
        String expected = "[cake, cookie, kiss, snap, wafer]";
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void testCS61AAndCS61BK3() {
        NgordnetQueryHandler studentHandler = AutograderBuddy.getHyponymsHandler(
                FREQUENCY_EECS_FILE, TOTAL_COUNTS_FILE, SYNSETS_EECS_FILE, HYPONYMS_EECS_FILE);
        List<String> words = new ArrayList<>();
        words.add("CS61A");
        words.add("CS61B");

        NgordnetQuery nq = new NgordnetQuery(words, 2010, 2020, 3);
        String actual = studentHandler.handle(nq);
        String expected = "[CS162, CS170, CS61B]";
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void testNoIntersectionK() {
        NgordnetQueryHandler studentHandler = AutograderBuddy.getHyponymsHandler(
                FREQUENCY_EECS_FILE, TOTAL_COUNTS_FILE, SYNSETS_EECS_FILE, HYPONYMS_EECS_FILE);
        List<String> words = new ArrayList<>();
        words.add("CS61A");
        words.add("nonexistent");

        NgordnetQuery nq = new NgordnetQuery(words, 2010, 2020, 5);
        String actual = studentHandler.handle(nq);
        String expected = "[]";
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void testThreeWordsK() {
        NgordnetQueryHandler studentHandler = AutograderBuddy.getHyponymsHandler(
                FREQUENCY_EECS_FILE, TOTAL_COUNTS_FILE, SYNSETS_EECS_FILE, HYPONYMS_EECS_FILE);
        List<String> words = new ArrayList<>();
        words.add("CS61A");
        words.add("CS61B");
        words.add("CS61C");

        NgordnetQuery nq = new NgordnetQuery(words, 2010, 2020, 2);
        String actual = studentHandler.handle(nq);
        // Should return intersection of all three, limited to top 2 by frequency
        assertThat(actual).contains("CS170");
    }

    @Test
    public void testKLargerThanAvailable() {
        NgordnetQueryHandler studentHandler = AutograderBuddy.getHyponymsHandler(
                FREQUENCY_EECS_FILE, TOTAL_COUNTS_FILE, SYNSETS_EECS_FILE, HYPONYMS_EECS_FILE);
        List<String> words = new ArrayList<>();
        words.add("bee");
        words.add("bean");

        NgordnetQuery nq = new NgordnetQuery(words, 2010, 2020, 100);
        String actual = studentHandler.handle(nq);
        // Should return all available words with non-zero counts
        assertThat(actual).isNotEqualTo("[]");
    }

    // TODO: Add more unit tests (including edge case tests) here.

    @Test
    public void testEmptyWordListK() {
        NgordnetQueryHandler studentHandler = AutograderBuddy.getHyponymsHandler(
                FREQUENCY_EECS_FILE, TOTAL_COUNTS_FILE, SYNSETS_EECS_FILE, HYPONYMS_EECS_FILE);
        List<String> words = new ArrayList<>();

        NgordnetQuery nq = new NgordnetQuery(words, 2010, 2020, 5);
        String actual = studentHandler.handle(nq);
        String expected = "[]";
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void testSameWordTwiceK() {
        NgordnetQueryHandler studentHandler = AutograderBuddy.getHyponymsHandler(
                FREQUENCY_EECS_FILE, TOTAL_COUNTS_FILE, SYNSETS_EECS_FILE, HYPONYMS_EECS_FILE);
        List<String> words = new ArrayList<>();
        words.add("CS61A");
        words.add("CS61A");

        NgordnetQuery nq = new NgordnetQuery(words, 2010, 2020, 3);
        String actual = studentHandler.handle(nq);
        String expected = "[CS170, CS61A, CS61B]";
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void testZeroK() {
        NgordnetQueryHandler studentHandler = AutograderBuddy.getHyponymsHandler(
                FREQUENCY_EECS_FILE, TOTAL_COUNTS_FILE, SYNSETS_EECS_FILE, HYPONYMS_EECS_FILE);
        List<String> words = new ArrayList<>();
        words.add("CS61A");
        words.add("CS61B");

        NgordnetQuery nq = new NgordnetQuery(words, 2010, 2020, 0);
        String actual = studentHandler.handle(nq);
        // Should return all hyponyms without frequency filtering
        assertThat(actual).contains("CS162");
        assertThat(actual).contains("CS170");
        assertThat(actual).contains("CS61B");
    }

    @Test
    public void testOneK() {
        NgordnetQueryHandler studentHandler = AutograderBuddy.getHyponymsHandler(
                FREQUENCY_EECS_FILE, TOTAL_COUNTS_FILE, SYNSETS_EECS_FILE, HYPONYMS_EECS_FILE);
        List<String> words = new ArrayList<>();
        words.add("CS61A");
        words.add("CS61B");

        NgordnetQuery nq = new NgordnetQuery(words, 2010, 2020, 1);
        String actual = studentHandler.handle(nq);
        String expected = "[CS61B]";
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void testDifferentTimeRange() {
        NgordnetQueryHandler studentHandler = AutograderBuddy.getHyponymsHandler(
                FREQUENCY_EECS_FILE, TOTAL_COUNTS_FILE, SYNSETS_EECS_FILE, HYPONYMS_EECS_FILE);
        List<String> words = new ArrayList<>();
        words.add("CS61A");
        words.add("CS61B");

        NgordnetQuery nq = new NgordnetQuery(words, 2015, 2025, 2);
        String actual = studentHandler.handle(nq);
        // Should still work with different time range
        assertThat(actual).contains("CS61B");
        assertThat(actual).contains("CS170");
    }
}
