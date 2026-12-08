package pl.edu.agh.to.familydistricts.preprocessing;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProcessedDatasetTest {

  @Test
  void keepsImmutableCopyOfRecords() {
    List<String> records = new ArrayList<>(List.of("a"));
    ProcessedDataset<String> dataset = new ProcessedDataset<>(List.of(), records, List.of());

    records.add("b");

    assertThat(dataset.records()).containsExactly("a");
  }
}
