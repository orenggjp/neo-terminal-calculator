package ui;

import parser.ExpressionParser;

public class AsciiGrapher {
  public static void plot(String expr, double xMin, double xMax, double yMin, double yMax) {
    if (xMin >= xMax || yMin >= yMax) {
      throw new IllegalArgumentException("Invalid plot bounds: min must be less than max.");
    }

    int width = 60;
    int height = 20;
    char[][] grid = new char[height][width];

    for (int r = 0; r < height; r++) {
      for (int c = 0; c < width; c++) {
        grid[r][c] = ' ';
      }
    }

    // Draw axes
    int xAxisRow = (int) Math.round((yMax / (yMax - yMin)) * (height - 1));
    int yAxisCol = (int) Math.round((-xMin / (xMax - xMin)) * (width - 1));

    if (xAxisRow >= 0 && xAxisRow < height) {
      for (int c = 0; c < width; c++) grid[xAxisRow][c] = '-';
    }
    if (yAxisCol >= 0 && yAxisCol < width) {
      for (int r = 0; r < height; r++) grid[r][yAxisCol] = '|';
    }
    if (xAxisRow >= 0 && xAxisRow < height && yAxisCol >= 0 && yAxisCol < width) {
      grid[xAxisRow][yAxisCol] = '+';
    }

    // Plot finite points only
    for (int c = 0; c < width; c++) {
      double x = xMin + (c / (double) (width - 1)) * (xMax - xMin);
      double y = ExpressionParser.eval(expr, x);
      if (!Double.isFinite(y)) continue;

      int r = (int) Math.round(((yMax - y) / (yMax - yMin)) * (height - 1));
      if (r >= 0 && r < height) {
        grid[r][c] = '*';
      }
    }

    System.out.printf("y max = %.2f%n", yMax);
    for (char[] row : grid) {
      System.out.println(new String(row));
    }
    System.out.printf("y min = %.2f | x: [%.2f, %.2f]%n", yMin, xMin, xMax);
  }
}

