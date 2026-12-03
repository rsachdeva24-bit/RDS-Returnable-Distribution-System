package com.returnableassets.desktop;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import java.util.*;

/** Focused canvas renderer for two actual time series; avoids JavaFX chart plot defaults. */
final class EditorialLineChart extends Region {
  private final Canvas canvas = new Canvas(); private List<Double> first = List.of(), second = List.of();
  EditorialLineChart(){getChildren().add(canvas);getStyleClass().add("editorial-canvas-chart");setMinHeight(250);}
  void setSeries(List<Double> primary,List<Double> comparison){first=primary;second=comparison;draw();}
  @Override protected void layoutChildren(){canvas.setWidth(getWidth());canvas.setHeight(getHeight());draw();}
  private void draw(){double w=canvas.getWidth(),h=canvas.getHeight();if(w<=0||h<=0)return;GraphicsContext g=canvas.getGraphicsContext2D();g.setFill(Color.web("#171612"));g.fillRect(0,0,w,h);double max=Math.max(1,Math.max(first.stream().mapToDouble(Double::doubleValue).max().orElse(0),second.stream().mapToDouble(Double::doubleValue).max().orElse(0)));g.setStroke(Color.web("#302D27"));for(int i=1;i<4;i++){double y=24+(h-52)*i/4;g.strokeLine(36,y,w-16,y);}drawSeries(g,first,max,Color.web("#C3A165"),w,h);drawSeries(g,second,max,Color.web("#EDE4D5"),w,h);}
  private void drawSeries(GraphicsContext g,List<Double> values,double max,Color color,double w,double h){if(values.isEmpty())return;g.setStroke(color);g.setLineWidth(2);for(int i=0;i<values.size();i++){double x=36+(w-52)*(values.size()==1?.5:(double)i/(values.size()-1));double y=24+(h-52)*(1-values.get(i)/max);if(i==0)g.beginPath();if(i==0)g.moveTo(x,y);else g.lineTo(x,y);g.stroke();g.setFill(color);g.fillOval(x-2.5,y-2.5,5,5);}}
}
