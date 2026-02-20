package fr.remika.gatherers;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.stream.Gatherer;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class CollapsersTest {

    @Test
    void collapseIntegers() {
        Gatherer<Integer, ?, Integer> integerGatherer = Collapsers.of(
            Integer::equals,
            (integer, _) -> integer
        );
        List<Integer> list = Stream.of(1, 1, 2, 3, 3, 3, 1, 5, 6, 6)
            .gather(integerGatherer)
            .toList();

        assertThat(list).containsExactly(1, 2, 3, 1, 5, 6);
    }

    @Test
    void collapseIntegersNoElement() {
        Gatherer<Integer, ?, Integer> integerGatherer = Collapsers.of(
            Integer::equals,
            (integer, _) -> integer
        );
        List<Integer> list = Stream.<Integer>of()
            .gather(integerGatherer)
            .toList();

        assertThat(list).isEmpty();
    }

    @Test
    void collapseIntegersOneElement() {
        Gatherer<Integer, ?, Integer> integerGatherer = Collapsers.of(
            Integer::equals,
            (integer, _) -> integer
        );
        List<Integer> list = Stream.of(1)
            .gather(integerGatherer)
            .toList();

        assertThat(list).containsExactly(1);
    }

    @Test
    void collapseDateRangeConsumptions() {
        record DateRange(
            Instant start,
            Instant end
        ) {}
        record DateRangeConsumption(
            DateRange dateRange,
            int consumption
        ) {}

        Gatherer<DateRangeConsumption, ?, DateRangeConsumption> dateRangeConsumptionGatherer = Collapsers.of(
            (dateRangeConsumption1, dateRangeConsumption2) ->
                dateRangeConsumption1.dateRange().end().equals(dateRangeConsumption2.dateRange().start()),
            (dateRangeConsumption1, dateRangeConsumption2) ->
                new DateRangeConsumption(
                    new DateRange(dateRangeConsumption1.dateRange().start(), dateRangeConsumption2.dateRange().end()),
                    dateRangeConsumption1.consumption() + dateRangeConsumption2.consumption()
                )
        );
        List<DateRangeConsumption> list = Stream.of(
                new DateRangeConsumption(
                    new DateRange(Instant.parse("2024-01-01T00:00:00Z"), Instant.parse("2024-01-02T00:00:00Z")),
                    10
                ),
                new DateRangeConsumption(
                    new DateRange(Instant.parse("2024-01-02T00:00:00Z"), Instant.parse("2024-01-03T00:00:00Z")),
                    20
                ),
                new DateRangeConsumption(
                    new DateRange(Instant.parse("2024-01-04T00:00:00Z"), Instant.parse("2024-01-05T00:00:00Z")),
                    30
                ),
                new DateRangeConsumption(
                    new DateRange(Instant.parse("2024-01-06T00:00:00Z"), Instant.parse("2024-01-08T00:00:00Z")),
                    40
                ),
                new DateRangeConsumption(
                    new DateRange(Instant.parse("2024-01-08T00:00:00Z"), Instant.parse("2024-01-09T00:00:00Z")),
                    50
                )
            )
            .gather(dateRangeConsumptionGatherer)
            .toList();

        assertThat(list).containsExactly(
            new DateRangeConsumption(
                new DateRange(Instant.parse("2024-01-01T00:00:00Z"), Instant.parse("2024-01-03T00:00:00Z")),
                30
            ),
            new DateRangeConsumption(
                new DateRange(Instant.parse("2024-01-04T00:00:00Z"), Instant.parse("2024-01-05T00:00:00Z")),
                30
            ),
            new DateRangeConsumption(
                new DateRange(Instant.parse("2024-01-06T00:00:00Z"), Instant.parse("2024-01-09T00:00:00Z")),
                90
            )
        );
    }

}