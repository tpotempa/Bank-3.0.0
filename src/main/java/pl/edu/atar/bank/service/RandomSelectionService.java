package pl.edu.atar.bank.service;

import pl.edu.atar.bank.util.RandomSelector;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class RandomSelectionService {

    public <T> T getRandomFrom(Collection<T> items) {
        return new RandomSelector<>(items).getRandom();
    }

    public <T> RandomSelector<T> createSelector(Collection<T> items) {
        return new RandomSelector<>(items);
    }
}