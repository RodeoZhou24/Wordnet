package main;

import browser.NgordnetQuery;
import browser.NgordnetQueryHandler;
import ngrams.NGramMap;
import java.util.List;

public class HyponymsHandler extends NgordnetQueryHandler {
    private WordNet wordNet;
    private NGramMap ngramMap;

    public HyponymsHandler(String synsetsFile, String hyponymsFile) {
        wordNet = new WordNet(synsetsFile, hyponymsFile);
        ngramMap = null; // Will be null for k=0 cases
    }

    public HyponymsHandler(String synsetsFile, String hyponymsFile, String wordsFile, String countsFile) {
        wordNet = new WordNet(synsetsFile, hyponymsFile);
        ngramMap = new NGramMap(wordsFile, countsFile);
    }

    @Override
    public String handle(NgordnetQuery q) {
        List<String> words = q.words();
        int k = q.k();
        int startYear = q.startYear();
        int endYear = q.endYear();

        if (words.isEmpty()) {
            return "[]";
        }

        List<String> hyponyms;

        if (k == 0) {
            // Handle k=0 case (no frequency filtering)
            if (words.size() == 1) {
                hyponyms = wordNet.hyponyms(words.get(0));
            } else {
                hyponyms = wordNet.hyponyms(words);
            }
        } else {
            // Handle k!=0 case (frequency filtering)
            if (ngramMap == null) {
                // No NGramMap available, return empty list
                return "[]";
            }
            hyponyms = wordNet.hyponyms(words, startYear, endYear, k, ngramMap);
        }

        return hyponyms.toString();
    }
}
