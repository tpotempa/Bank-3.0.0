package pl.edu.atar.bank.util;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.security.SecureRandom;

public class RandomSelector<T> {

    private final List<T> items;
    private final Random random = ThreadLocalRandom.current();
    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public RandomSelector() {
        this.items = new ArrayList<>();
    }

    public RandomSelector(Collection<T> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Items collection cannot be null or empty!");
        }
        this.items = new ArrayList<>(items);
    }

    public T getRandom() {
        return items.get(ThreadLocalRandom.current().nextInt(items.size()));
    }

    public List<T> getRandomUnique(int count) {
        if (count > items.size()) {
            throw new IllegalArgumentException("Requested count exceeds available items!");
        }
        List<T> shuffled = new ArrayList<>(items);
        Collections.shuffle(shuffled, random);
        return shuffled.subList(0, count);
    }

    public int size() {
        return items.size();
    }

    public String generateRandom(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }

        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHABET.charAt(SECURE_RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    public String generateRandom(int length, String customAlphabet) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be positive");
        }
        if (customAlphabet == null || customAlphabet.isEmpty()) {
            throw new IllegalArgumentException("Custom alphabet cannot be null or empty");
        }

        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(customAlphabet.charAt(SECURE_RANDOM.nextInt(customAlphabet.length())));
        }
        return sb.toString();
    }
}