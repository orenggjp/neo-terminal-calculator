package parser;

public class ExpressionParser {
  private final String str;
  private int pos = -1, ch;
  private final double xVal;

  public ExpressionParser(String str, double xVal) {
    this.str = str;
    this.xVal = xVal;
  }

  public static double eval(String expr, double x) {
    return new ExpressionParser(expr, x).parse();
  }

  private void nextChar() {
    ch = (++pos < str.length()) ? str.charAt(pos) : -1;
  }

  private boolean eat(int charToEat) {
    while (ch == ' ') nextChar();
    if (ch == charToEat) {
      nextChar();
      return true;
    }
    return false;
  }

  public double parse() {
    nextChar();
    double x = parseExpression();
    while (ch == ' ') nextChar();
    if (pos < str.length()) {
      throw new IllegalArgumentException("Unexpected character: '" + (char) ch + "'");
    }
    return x;
  }

  private double parseExpression() {
    double x = parseTerm();
    for (;;) {
      if (eat('+')) x += parseTerm();
      else if (eat('-')) x -= parseTerm();
      else return x;
    }
  }

  private double parseTerm() {
    double x = parseUnary();
    for (;;) {
      if (eat('*')) x *= parseUnary();
      else if (eat('/')) x /= parseUnary();
      else return x;
    }
  }

  private double parseUnary() {
    if (eat('+')) return parseUnary();
    if (eat('-')) return -parseUnary();
    return parsePower();
  }

  private double parsePower() {
    double x = parsePrimary();
    if (eat('^')) {
      x = Math.pow(x, parseUnary());
    }
    return x;
  }

  private double parsePrimary() {
    while (ch == ' ') nextChar();
    double x;
    int startPos = this.pos;

    if (eat('(')) {
      x = parseExpression();
      if (!eat(')')) {
        throw new IllegalArgumentException("Missing closing parenthesis ')'");
      }
    } else if ((ch >= '0' && ch <= '9') || ch == '.') {
      while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
      x = Double.parseDouble(str.substring(startPos, this.pos));
    } else if (ch >= 'a' && ch <= 'z') {
      while (ch >= 'a' && ch <= 'z') nextChar();
      String token = str.substring(startPos, this.pos);
      x = switch (token) {
        case "x" -> xVal;
        case "pi" -> Math.PI;
        case "e" -> Math.E;
        default -> {
          double arg = parseUnary();
          yield switch (token) {
            case "sqrt" -> Math.sqrt(arg);
            case "sin" -> Math.sin(arg);
            case "cos" -> Math.cos(arg);
            case "tan" -> Math.tan(arg);
            case "ln" -> Math.log(arg);
            case "exp" -> Math.exp(arg);
            case "abs" -> Math.abs(arg);
            default -> throw new IllegalArgumentException("Unknown function or constant: " + token);
          };
        }
      };
    } else {
      throw new IllegalArgumentException(
              ch == -1 ? "Unexpected end of expression" : "Unexpected character: '" + (char) ch + "'");
    }
    return x;
  }
}

