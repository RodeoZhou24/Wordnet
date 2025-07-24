package main;

import ngrams.NGramMap;
import ngrams.TimeSeries;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

/**
 * WordNet class that loads synsets and hyponym data, and provides
 * methods to find hyponyms of given words.
 */
public class WordNet {
    private Graph graph;
    private HashMap<String, List<Integer>> wordToSynsets;
    private HashMap<Integer, List<String>> synsetToWords;

    /**
     * Creates a WordNet from the given synsets and hyponyms files.
     */
    public WordNet(String synsetsFile, String hyponymsFile) {
        graph = new Graph();
        wordToSynsets = new HashMap<>();
        synsetToWords = new HashMap<>();
        
        loadSynsets(synsetsFile);
        loadHyponyms(hyponymsFile);
    }

    /**
     * Loads synsets from the synsets file.
     * Format: synset_id,words,definition
     */
    private void loadSynsets(String filename) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    int synsetId = Integer.parseInt(parts[0]);
                    String[] words = parts[1].split(" ");
                    
                    // Store words for this synset
                    List<String> wordList = new ArrayList<>();
                    for (String word : words) {
                        wordList.add(word);
                        
                        // Map word to synset IDs
                        if (!wordToSynsets.containsKey(word)) {
                            wordToSynsets.put(word, new ArrayList<>());
                        }
                        wordToSynsets.get(word).add(synsetId);
                    }
                    
                    synsetToWords.put(synsetId, wordList);
                    graph.addNode(synsetId);
                }
            }
            reader.close();
        } catch (IOException e) {
            throw new RuntimeException("Error reading synsets file: " + filename);
        }
    }

    /**
     * Loads hyponym relationships from the hyponyms file.
     * Format: parent_id,child_id1,child_id2,...
     */
    private void loadHyponyms(String filename) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 2) {
                    int parentId = Integer.parseInt(parts[0]);
                    for (int i = 1; i < parts.length; i++) {
                        int childId = Integer.parseInt(parts[i]);
                        graph.addEdge(parentId, childId);
                    }
                }
            }
            reader.close();
        } catch (IOException e) {
            throw new RuntimeException("Error reading hyponyms file: " + filename);
        }
    }

    /**
     * Returns all hyponyms of the given word, including the word itself.
     * Result is sorted alphabetically with no duplicates.
     */
    public List<String> hyponyms(String word) {
        if (!wordToSynsets.containsKey(word)) {
            return new ArrayList<>();
        }
        
        Set<String> hyponymSet = new HashSet<>();
        
        // Get all synsets containing this word
        List<Integer> synsets = wordToSynsets.get(word);
        
        // For each synset, find all reachable synsets
        for (int synsetId : synsets) {
            List<Integer> reachable = graph.getAllReachable(synsetId);
            
            // Convert synset IDs to words
            for (int reachableId : reachable) {
                if (synsetToWords.containsKey(reachableId)) {
                    hyponymSet.addAll(synsetToWords.get(reachableId));
                }
            }
        }
        
        // Convert to sorted list
        List<String> result = new ArrayList<>(hyponymSet);
        Collections.sort(result);
        return result;
    }

    /**
     * Returns hyponyms that are common to all words in the list.
     */
    public List<String> hyponyms(List<String> words) {
        if (words.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Start with hyponyms of first word
        Set<String> result = new HashSet<>(hyponyms(words.get(0)));
        
        // Intersect with hyponyms of remaining words
        for (int i = 1; i < words.size(); i++) {
            Set<String> currentHyponyms = new HashSet<>(hyponyms(words.get(i)));
            result.retainAll(currentHyponyms);
        }
        
        // Convert to sorted list
        List<String> sortedResult = new ArrayList<>(result);
        Collections.sort(sortedResult);
        return sortedResult;
    }

    /**
     * Returns the k most popular hyponyms of the given words in the specified time range.
     * Popularity is defined as the total count of the word in the time range.
     * Words with zero counts are excluded.
     */
    public List<String> hyponyms(List<String> words, int startYear, int endYear, int k, NGramMap ngramMap) {
        if (k == 0) {
            return hyponyms(words);
        }

        // Get all hyponyms first
        List<String> allHyponyms = hyponyms(words);

        // Create a list of (word, totalCount) pairs for words with non-zero counts
        List<WordCount> wordCounts = new ArrayList<>();

        for (String word : allHyponyms) {
            TimeSeries countHistory = ngramMap.countHistory(word, startYear, endYear);
            double totalCount = countHistory.sum();

            // Only include words with non-zero counts
            if (totalCount > 0) {
                wordCounts.add(new WordCount(word, totalCount));
            }
        }

        // Sort by count (descending), then by word (ascending) for ties
        wordCounts.sort((a, b) -> {
            int countComparison = Double.compare(b.count, a.count);
            if (countComparison != 0) {
                return countComparison;
            }
            return a.word.compareTo(b.word);
        });

        // Take the top k words and sort them alphabetically
        List<String> result = new ArrayList<>();
        int limit = Math.min(k, wordCounts.size());
        for (int i = 0; i < limit; i++) {
            result.add(wordCounts.get(i).word);
        }

        Collections.sort(result);
        return result;
    }

    /**
     * Helper class to store word and its count.
     */
    private static class WordCount {
        String word;
        double count;

        WordCount(String word, double count) {
            this.word = word;
            this.count = count;
        }
    }
}
