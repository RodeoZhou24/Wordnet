package main;

import browser.NgordnetQuery;
import browser.NgordnetQueryHandler;
import ngrams.NGramMap;
import java.util.List;
import java.util.ArrayList;

public class HyponymsHandler extends NgordnetQueryHandler {
    private WordNet wordNet;
    private NGramMap ngramMap;

    public HyponymsHandler(String synsetsFile, String hyponymsFile) {
        wordNet = new WordNet(synsetsFile, hyponymsFile);
        ngramMap = null;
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

        List<String> result;

        if (k == 0) {
            if (words.size() == 1) {
                result = wordNet.hyponyms(words.get(0));
            } else {
                result = wordNet.hyponyms(words);
            }
        } else {
            if (ngramMap == null) {
                return "[]";
            }
            result = wordNet.hyponyms(words, startYear, endYear, k, ngramMap);
        }

        return result.toString();
    }
}
