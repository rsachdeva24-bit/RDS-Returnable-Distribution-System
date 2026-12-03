package com.returnableassets.desktop;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

/** Shared, native JavaFX visual primitives for the Editorial Operations shell. */
final class EditorialUi {
  private EditorialUi() { }

  static VBox header(String eyebrow, String title, String description, Node... actions) {
    Label meta = new Label(eyebrow); meta.getStyleClass().add("kicker");
    Label heading = new Label(title); heading.getStyleClass().add("editorial-title");
    VBox copy = new VBox(7, meta, heading, new Label(description));
    HBox row = new HBox(24, copy); HBox.setHgrow(copy, Priority.ALWAYS);
    if (actions.length > 0) row.getChildren().addAll(actions);
    row.setPadding(new Insets(4, 0, 16, 0));
    return new VBox(row);
  }

  static VBox metricCard(String label, String value, String detail) {
    Label l = new Label(label.toUpperCase()); l.getStyleClass().add("metric-label");
    Label v = new Label(value); v.getStyleClass().add("card-value");
    VBox card = new VBox(8, l, v);
    if (detail != null && !detail.isBlank()) card.getChildren().add(new Label(detail));
    card.getStyleClass().add("metric-card"); card.setMinWidth(170); return card;
  }

  static VBox panel(String title, Node content) {
    Label heading = new Label(title); heading.getStyleClass().add("panel-title");
    VBox panel = new VBox(14, heading, content); panel.getStyleClass().add("editorial-panel"); return panel;
  }

  static VBox empty(String message) {
    Label label = new Label(message); label.getStyleClass().add("empty-state");
    VBox box = new VBox(label); box.getStyleClass().add("editorial-panel"); box.setPadding(new Insets(28)); return box;
  }
}
