import java.math.BigDecimal;
import java.math.MathContext;


public class CalculatorLogic {

    private static final int MAX_DIGITS = 15;

    private double firstNumber = 0;
    private String operator = "";
    private boolean startNew = true;
    private String display = "0";
    private String expression = "";   

    public String getDisplay() {
        return display;
    }

    public String getExpression() {
        return expression;
    }

    
    public void pressDigit(String digit) {
        if (startNew || display.equals("0")) {
            display = digit;
            startNew = false;
        } else if (display.length() < MAX_DIGITS) {
            display = display + digit;
        }
    }

    public void pressDecimal() {
        if (startNew) {
            display = "0.";
            startNew = false;
        } else if (!display.contains(".") && !display.contains("E")
                && display.length() < MAX_DIGITS) {
            display = display + ".";
        }
    }

    

    public void pressBackspace() {
        if (display.equals("Error")) {
            display = "0";
            startNew = true;
            return;
        }
        if (startNew) {
            return; 
        }
        if (display.length() <= 1) {
            display = "0";
        } else {
            display = display.substring(0, display.length() - 1);
            if (display.equals("-") || display.equals("-0")) {
                display = "0";
            }
        }
    }

    public void pressNegate() {
        if (display.equals("Error") || display.equals("0")) {
            return;
        }
        if (display.startsWith("-")) {
            display = display.substring(1);
        } else {
            display = "-" + display;
        }
    }

    public void pressPercent() {
        if (display.equals("Error")) {
            return;
        }
        display = format(readDisplay() / 100.0);
        startNew = false;
    }

   

    public void pressOperator(String op) {
        if (display.equals("Error")) {
            display = "0";
        }
        if (!operator.isEmpty() && !startNew) {
           
            calculate(readDisplay());
            if (display.equals("Error")) {
                expression = "";
                return;
            }
        }
        firstNumber = readDisplay();
        operator = op;
        startNew = true;
        expression = format(firstNumber) + " " + op;
    }

    public void pressEquals() {
        if (operator.isEmpty()) {
            return;
        }
        double second = readDisplay();
        String fullExpression = format(firstNumber) + " " + operator + " " + format(second) + " =";
        calculate(second);
        expression = display.equals("Error") ? "" : fullExpression;
        operator = "";
        startNew = true;
    }

    public void clear() {
        display = "0";
        firstNumber = 0;
        operator = "";
        startNew = true;
        expression = "";
    }

    

    private double readDisplay() {
        try {
            return Double.parseDouble(display);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private void showError() {
        display = "Error";
        operator = "";
        firstNumber = 0;
        startNew = true;
    }

    private void calculate(double second) {
        double result;
        switch (operator) {
            case "+":
                result = firstNumber + second;
                break;
            case "-":
                result = firstNumber - second;
                break;
            case "*":
                result = firstNumber * second;
                break;
            case "/":
                if (second == 0) {
                    showError();
                    return;
                }
                result = firstNumber / second;
                break;
            default:
                return;
        }
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            showError();
            return;
        }
        display = format(result);
        firstNumber = result;
    }

    
    private String format(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "Error";
        }
        BigDecimal bd = new BigDecimal(Double.toString(value)).round(new MathContext(15));
        if (bd.signum() == 0) {
            return "0";
        }
        bd = bd.stripTrailingZeros();
        double abs = Math.abs(value);
        if (abs >= 1e15 || abs < 1e-10) {
            return bd.toString();
        }
        return bd.toPlainString();
    }
}
