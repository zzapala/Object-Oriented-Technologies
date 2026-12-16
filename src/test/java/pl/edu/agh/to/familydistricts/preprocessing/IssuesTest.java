package pl.edu.agh.to.familydistricts.preprocessing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

class IssuesTest {

  @Test
  void sortsByRecordAndKeepsInsertionOrderWithinRecord() {
    Issues issues = new Issues();
    issues.add("b", "pierwsza");
    issues.add("a", "druga");
    issues.add("b", "trzecia");

    assertThat(issues.sortedBy(Comparator.naturalOrder()))
        .containsExactly(
            new Issue("a", "druga"), new Issue("b", "pierwsza"), new Issue("b", "trzecia"));
  }

  @Test
  void describesSkippedRow() {
    Issues issues = new Issues();
    issues.skippedRow("wiersz 3", "brak wartości w kolumnie RSPO");

    assertThat(issues.sortedBy(Comparator.naturalOrder()))
        .containsExactly(
            new Issue(
                "wiersz 3",
                "pominięto wiersz, którego nie da się odczytać: brak wartości w kolumnie RSPO"));
  }

  @Test
  void returnsImmutableList() {
    Issues issues = new Issues();
    List<Issue> sorted = issues.sortedBy(Comparator.naturalOrder());

    assertThatThrownBy(() -> sorted.add(new Issue("a", "b")))
        .isInstanceOf(UnsupportedOperationException.class);
  }
}
