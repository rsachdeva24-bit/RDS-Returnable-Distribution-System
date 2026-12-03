package com.returnableassets.desktop;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import java.util.*;

/** Purpose-built native visualizations that avoid Modena chart rendering. */
final class EditorialCharts {
  private EditorialCharts() { }
  static VBox inventory(JsonNode inventory) {
    VBox rows = new VBox(12); rows.getStyleClass().add("editorial-panel"); rows.getChildren().add(new Label("Inventory composition"));
    for (JsonNode item : inventory) {
      int a=item.path("available").asInt(), o=item.path("outstanding").asInt(), d=item.path("damaged").asInt(), total=Math.max(1,a+o+d);
      GridPane bar=new GridPane();bar.getStyleClass().add("segmented-progress-bar");add(bar,0,a,total,"segment-available");add(bar,1,o,total,"segment-outstanding");add(bar,2,d,total,"segment-damaged");
      rows.getChildren().addAll(new Label(item.path("name").asText()+" · "+(a+o+d)+" units"),bar);
    } return rows;
  }
  static VBox ranked(JsonNode values,String title,String unit) {
    List<Map.Entry<String,Double>> list=new ArrayList<>();values.fields().forEachRemaining(e->list.add(Map.entry(e.getKey(),e.getValue().asDouble())));list.sort(Map.Entry.<String,Double>comparingByValue().reversed());double max=Math.max(1,list.stream().mapToDouble(Map.Entry::getValue).max().orElse(1));VBox box=new VBox(11);box.getStyleClass().add("editorial-panel");box.getChildren().add(new Label(title));for(var e:list){Region fill=new Region();fill.getStyleClass().add("ranked-fill");fill.setPrefWidth(360*e.getValue()/max);HBox lane=new HBox(fill);lane.getStyleClass().add("ranked-lane");box.getChildren().addAll(new Label(e.getKey()+"  "+String.format("%.0f",e.getValue())+" "+unit),lane);}return box;
  }
  private static void add(GridPane bar,int index,int quantity,int total,String style){Region r=new Region();r.getStyleClass().add(style);r.setMinHeight(14);bar.add(r,index,0);ColumnConstraints c=new ColumnConstraints(Math.max(1,quantity*100.0/total));c.setHgrow(Priority.ALWAYS);bar.getColumnConstraints().add(c);}
}
