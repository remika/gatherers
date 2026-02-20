package fr.remika.gatherers;

import java.util.function.BiPredicate;
import java.util.function.BinaryOperator;
import java.util.stream.Gatherer;

import static java.util.stream.Gatherer.Integrator;

public final class Collapsers {

    private Collapsers() {
    }

    public static <T> Gatherer<T, ?, T> of(
        BiPredicate<T, T> collapsible,
        BinaryOperator<T> merger
    ) {
        class State {
            T element = null;
        }
        return Gatherer.ofSequential(
            State::new,
            Integrator.ofGreedy((state, element, downstream) -> {
                if (state.element == null) {
                    state.element = element;
                } else if (collapsible.test(state.element, element)) {
                    state.element = merger.apply(state.element, element);
                } else {
                    downstream.push(state.element);
                    state.element = element;
                }
                return true;
            }),
            (state, downstream) -> {
                if (state.element != null) {
                    downstream.push(state.element);
                }
            }
        );
    }

}
