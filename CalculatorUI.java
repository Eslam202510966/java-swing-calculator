import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import javax.swing.*;


 
public class CalculatorUI extends JFrame implements ActionListener {

    private static final String BACK = "\u2190"; 
    private static final String SIGN = "\u00B1"; 

    private final JTextField display;
    private final JLabel expressionLabel;
    private final CalculatorLogic logic = new CalculatorLogic();

    
    private final Color WINDOW_COLOR   = new Color(243, 232, 255);   
    private final Color DISPLAY_BG     = new Color(255, 255, 255);   
    private final Color DISPLAY_TEXT   = new Color(88, 28, 135);     
    private final Color EXPRESSION_TXT = new Color(147, 112, 219);   
    private final Color NUMBER_COLOR   = new Color(168, 85, 247);    
    private final Color FUNCTION_COLOR = new Color(139, 92, 246);    
    private final Color OPERATOR_COLOR = new Color(107, 33, 168);    
    private final Color EQUALS_COLOR   = new Color(217, 70, 239);    
    private final Color CLEAR_COLOR    = new Color(236, 72, 153);    
    private final Color BUTTON_TEXT    = Color.WHITE;               
    

   
    private final String[] labels = {
            BACK, SIGN, "%", ".",
            "1", "2", "3", "Clear",
            "4", "5", "6", "=",
            "7", "8", "9", "0",
            "+", "-", "*", "/"
    };

    public CalculatorUI() {
        setTitle("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));
        getContentPane().setBackground(WINDOW_COLOR);

       
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(DISPLAY_BG);
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        expressionLabel = new JLabel(" ");
        expressionLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        expressionLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        expressionLabel.setForeground(EXPRESSION_TXT);
        topPanel.add(expressionLabel, BorderLayout.NORTH);

        display = new JTextField(logic.getDisplay());
        display.setEditable(false);
        display.setFocusable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("Arial", Font.BOLD, 28));
        display.setBackground(DISPLAY_BG);
        display.setForeground(DISPLAY_TEXT);
        display.setBorder(BorderFactory.createEmptyBorder());
        topPanel.add(display, BorderLayout.CENTER);

        topPanel.setPreferredSize(new Dimension(300, 85));
        add(topPanel, BorderLayout.NORTH);

       
        JPanel buttonPanel = new JPanel(new GridLayout(5, 4, 5, 5));
        buttonPanel.setBackground(WINDOW_COLOR);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        for (String label : labels) {
            JButton button = new JButton(label);
            button.setFont(new Font("Arial", Font.BOLD, 18));
            button.setMargin(new Insets(0, 0, 0, 0));
            button.setForeground(BUTTON_TEXT);
            button.setBackground(getButtonColor(label));
            button.setOpaque(true);            
            button.setBorderPainted(false);    
            button.setFocusable(false);        
            button.addActionListener(this);
            buttonPanel.add(button);
        }
        add(buttonPanel, BorderLayout.CENTER);

        setupKeyboard();

        setSize(320, 480);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    
    private Color getButtonColor(String label) {
        if (label.equals("Clear")) {
            return CLEAR_COLOR;
        } else if (label.equals("=")) {
            return EQUALS_COLOR;
        } else if (label.equals("+") || label.equals("-")
                || label.equals("*") || label.equals("/")) {
            return OPERATOR_COLOR;
        } else if (label.equals(BACK) || label.equals(SIGN)
                || label.equals("%") || label.equals(".")) {
            return FUNCTION_COLOR;
        } else {
            return NUMBER_COLOR;
        }
    }

   

    private void setupKeyboard() {
        for (char c : "0123456789+-*/%.".toCharArray()) {
            bindKey(String.valueOf(c), KeyStroke.getKeyStroke(c));
        }
        bindKey(".", KeyStroke.getKeyStroke(','));
        bindKey("=", KeyStroke.getKeyStroke('='),
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0));
        bindKey(BACK, KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0));
        bindKey("Clear", KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
    }

    private void bindKey(final String command, KeyStroke... strokes) {
        JRootPane root = getRootPane();
        InputMap inputMap = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = root.getActionMap();
        String actionName = "calc-" + command;

        if (actionMap.get(actionName) == null) {
            actionMap.put(actionName, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handle(command);
                }
            });
        }
        for (KeyStroke stroke : strokes) {
            inputMap.put(stroke, actionName);
        }
    }

    

    @Override
    public void actionPerformed(ActionEvent e) {
        handle(e.getActionCommand());
    }

    private void handle(String cmd) {
        if (cmd.length() == 1 && Character.isDigit(cmd.charAt(0))) {
            logic.pressDigit(cmd);
        } else if (cmd.equals("Clear")) {
            logic.clear();
        } else if (cmd.equals("=")) {
            logic.pressEquals();
        } else if (cmd.equals(".")) {
            logic.pressDecimal();
        } else if (cmd.equals(BACK)) {
            logic.pressBackspace();
        } else if (cmd.equals(SIGN)) {
            logic.pressNegate();
        } else if (cmd.equals("%")) {
            logic.pressPercent();
        } else {
            logic.pressOperator(cmd); 
        }
        refresh();
    }

    private void refresh() {
        String text = logic.getDisplay();
        display.setText(text);
       
        display.setFont(new Font("Arial", Font.BOLD, text.length() > 12 ? 20 : 28));

        String expr = logic.getExpression();
        expressionLabel.setText(expr.isEmpty() ? " " : expr);
    }
}
