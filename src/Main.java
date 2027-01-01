import java.util.Scanner;
import math.CalculusUtils;
import parser.ExpressionParser;
import ui.AsciiGrapher;

public class Main {
  public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    System.out.println("=== Neo Terminal Calculator ===");
    System.out.println("Supported: +, -, *, /, ^, sin, cos, tan, sqrt, ln, exp, abs, pi, e");
    System.out.println("Type 'exit' at any time to quit.\n");

    while (true) {
      System.out.print("Enter f(x) [default: sin(x) * x]: ");
      String func = scanner.nextLine().trim();
      if (func.equalsIgnoreCase("exit")) break;
      if (func.isEmpty()) func = "sin(x) * x";

      try {
        // Validate syntax immediately before prompting for parameters
        ExpressionParser.eval(func, 1.0);

        double evalX = readDouble(scanner, "Evaluate at x [default: 2.0]: ", 2.0);
        double intA = readDouble(scanner, "Integrate lower bound a [default: 0]: ", 0.0);
        double intB = readDouble(scanner, "Integrate upper bound b [default: 3.1416]: ", Math.PI);
        double rootGuess = readDouble(scanner, "Root initial guess [default: 3.0]: ", 3.0);

        System.out.println("\n--- Results for f(x) = " + func + " ---");
        System.out.printf("f(%.4f)          = %.4f%n", evalX, ExpressionParser.eval(func, evalX));
        System.out.printf("f'(%.4f)         = %.4f%n", evalX, CalculusUtils.derivative(func, evalX));
        System.out.printf("∫[%.2f, %.2f]      = %.4f%n", intA, intB, CalculusUtils.integrate(func, intA, intB, 100));

        double root = CalculusUtils.findRoot(func, rootGuess);
        if (Double.isNaN(root)) {
          System.out.println("Root near " + rootGuess + "   = Did not converge");
        } else {
          System.out.printf("Root near %.2f     = %.4f%n", rootGuess, root);
        }

        System.out.print("\nCustomize plot window? (y/N): ");
        String customPlot = scanner.nextLine().trim();
        double xMin = -6.5, xMax = 6.5, yMin = -5.0, yMax = 5.0;
        if (customPlot.equalsIgnoreCase("y")) {
          xMin = readDouble(scanner, "xMin [default: -6.5]: ", -6.5);
          xMax = readDouble(scanner, "xMax [default: 6.5]: ", 6.5);
          yMin = readDouble(scanner, "yMin [default: -5.0]: ", -5.0);
          yMax = readDouble(scanner, "yMax [default: 5.0]: ", 5.0);
        }

        System.out.println();
        AsciiGrapher.plot(func, xMin, xMax, yMin, yMax);
        System.out.println();

      } catch (IllegalArgumentException e) {
        System.out.println("Error: " + e.getMessage() + "\n");
      }
    }

    System.out.println("Goodbye!");
    scanner.close();
  }

  private static double readDouble(Scanner scanner, String prompt, double defaultVal) {
    while (true) {
      System.out.print(prompt);
      String input = scanner.nextLine().trim();
      if (input.isEmpty()) return defaultVal;
      try {
        return Double.parseDouble(input);
      } catch (NumberFormatException e) {
        System.out.println("Invalid number. Please enter a valid decimal or press Enter for default.");
      }
    }
  }
}


