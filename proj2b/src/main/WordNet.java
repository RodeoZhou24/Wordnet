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
        return findHyponymsForSingleWord(word);
    }

    private List<String> findHyponymsForSingleWord(String word) {
        if (!wordToSynsets.containsKey(word)) {
            return new ArrayList<>();
        }

        HashSet<String> wdSet = new HashSet<>();
        List<Integer> synsets = wordToSynsets.get(word);

        for (int id : synsets) {
            List<Integer> reachable = graph.getAllReachable(id);

            for (int nodeId : reachable) {
                if (synsetToWords.containsKey(nodeId)) {
                    List<String> wds = synsetToWords.get(nodeId);
                    for (String w : wds) {
                        wdSet.add(w);
                    }
                }
            }
        }

        ArrayList<String> res = new ArrayList<>();
        for (String w : wdSet) {
            res.add(w);
        }
        Collections.sort(res);
        return res;
    }

    public List<String> hyponyms(List<String> words) {
        if (words.isEmpty()) {
            return new ArrayList<>();
        }

        HashSet<String> common = new HashSet<>(hyponyms(words.get(0)));

        for (int i = 1; i < words.size(); i++) {
            HashSet<String> curr = new HashSet<>(hyponyms(words.get(i)));
            common.retainAll(curr);
        }

        ArrayList<String> res = new ArrayList<>(common);
        Collections.sort(res);
        return res;
    }

    public List<String> hyponyms(List<String> words, int startYear, int endYear, int k, NGramMap ngramMap) {
        if (k == 0) {
            return hyponyms(words);
        }

        List<String> allHyps = hyponyms(words);

        ArrayList<String> validWds = new ArrayList<>();
        ArrayList<Double> freqs = new ArrayList<>();

        for (int i = 0; i < allHyps.size(); i++) {
            String wd = allHyps.get(i);
            TimeSeries ts = ngramMap.countHistory(wd, startYear, endYear);
            double cnt = ts.sum();

            if (cnt > 0.0) {
                validWds.add(wd);
                freqs.add(cnt);
            }
        }

        for (int i = 0; i < validWds.size(); i++) {
            for (int j = i + 1; j < validWds.size(); j++) {
                double cnt1 = freqs.get(i);
                double cnt2 = freqs.get(j);

                boolean swap = false;
                if (cnt1 < cnt2) {
                    swap = true;
                } else if (cnt1 == cnt2) {
                    String w1 = validWds.get(i);
                    String w2 = validWds.get(j);
                    if (w1.compareTo(w2) > 0) {
                        swap = true;
                    }
                }

                if (swap) {
                    String tmpW = validWds.get(i);
                    validWds.set(i, validWds.get(j));
                    validWds.set(j, tmpW);

                    Double tmpC = freqs.get(i);
                    freqs.set(i, freqs.get(j));
                    freqs.set(j, tmpC);
                }
            }
        }

        ArrayList<String> res = new ArrayList<>();
        int lim = k;
        if (validWds.size() < k) {
            lim = validWds.size();
        }

        for (int i = 0; i < lim; i++) {
            res.add(validWds.get(i));
        }

        Collections.sort(res);
        return res;
    }


}
