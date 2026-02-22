package com.spa.monkeytyper.service;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class WordGeneratorService {

    private static final String[] WORD_POOL = {
            "the", "be", "to", "of", "and", "a", "in", "that", "have", "it",
            "for", "not", "on", "with", "he", "as", "you", "do", "at", "this",
            "but", "his", "by", "from", "they", "we", "say", "her", "she", "or",
            "an", "will", "my", "one", "all", "would", "there", "their", "what",
            "so", "up", "out", "if", "about", "who", "get", "which", "go", "me",
            "when", "make", "can", "like", "time", "no", "just", "him", "know",
            "take", "people", "into", "year", "your", "good", "some", "could",
            "them", "see", "other", "than", "then", "now", "look", "only", "come",
            "its", "over", "think", "also", "back", "after", "use", "two", "how",
            "our", "work", "first", "well", "way", "even", "new", "want", "because",
            "any", "these", "give", "day", "most", "us", "between", "need", "large",
            "often", "hand", "high", "place", "hold", "free", "real", "life", "few",
            "north", "open", "seem", "together", "next", "white", "children", "begin",
            "got", "walk", "example", "ease", "paper", "group", "always", "music",
            "those", "both", "mark", "book", "letter", "until", "mile", "river",
            "car", "feet", "care", "second", "enough", "plain", "girl", "usual",
            "young", "ready", "above", "ever", "red", "list", "though", "feel",
            "talk", "bird", "soon", "body", "dog", "family", "direct", "pose",
            "leave", "song", "measure", "door", "product", "black", "short", "numeral",
            "class", "wind", "question", "happen", "complete", "ship", "area", "half",
            "rock", "order", "fire", "south", "problem", "piece", "told", "knew",
            "pass", "since", "top", "whole", "king", "space", "heard", "best", "hour",
            "better", "true", "during", "hundred", "five", "remember", "step", "early",
            "hold", "west", "ground", "interest", "reach", "fast", "verb", "sing"
    };

    private static final Random RANDOM = new Random();

    public String generateText(int wordCount) {
        List<String> words = new ArrayList<>(List.of(WORD_POOL));
        Collections.shuffle(words, RANDOM);

        int count = Math.min(wordCount, words.size());
        return String.join(" ", words.subList(0, count));
    }


    public String generateTextForDuration(int seconds) {
        int wordCount = switch (seconds) {
            case 15 -> 40;
            case 30 -> 70;
            case 60 -> 130;
            default -> (int) (seconds * 2.2);
        };
        return generateText(wordCount);
    }
}
