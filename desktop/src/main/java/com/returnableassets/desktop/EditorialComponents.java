package com.returnableassets.desktop;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import java.util.*;

/** Small native JavaFX primitives shared by Editorial Operations pages. */
final class EditorialComponents {
  private EditorialComponents() { }

  static VBox segmentedProgress(LinkedHashMap<String, Integer> values) {
    int total = values.values().stream().mapToInt(Integer::intValue).sum();
    GridPane bar = new GridPane();
    bar.getStyleClass().add("segmented-progress-bar");
    int column = 0;
    for (Map.Entry<String, Integer> entry : values.entrySet()) {
      Region segment = new Region();
      segment.getStyleClass().add("segment-" + entry.getKey().toLowerCase().replace(' ', '-'));
      segment.setMinHeight(18);
      bar.add(segment, column, 0);
      ColumnConstraints constraints = new ColumnConstraints();
      constraints.setPercentWidth(total == 0 ? 25 : Math.max(1, entry.getValue() * 100.0 / total));
      constraints.setHgrow(Priority.ALWAYS);
      bar.getColumnConstraints().add(constraints);
      column++;
    }
    FlowPane legend = new FlowPane(14, 8);
    for (Map.Entry<String, Integer> entry : values.entrySet()) legend.getChildren().add(new Label(entry.getKey() + "  " + entry.getValue() + " units"));
    VBox panel = new VBox(12, new Label("Recovery composition"), bar, legend);
    panel.getStyleClass().add("progress-panel");
    panel.setPadding(new Insets(18));
    return panel;
  }
}
