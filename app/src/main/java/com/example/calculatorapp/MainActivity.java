package com.example.calculatorapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;
    private TextView tvExpression;
    private boolean isBracketOpen = false;
    
    // Store history session
    public static ArrayList<String> historyList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("");
        }

        tvDisplay = findViewById(R.id.tvDisplay);
        tvExpression = findViewById(R.id.tvExpression);

        View.OnClickListener numberClickListener = v -> {
            Button btn = (Button) v;
            String text = btn.getText().toString();
            
            // If result was just calculated, start fresh on next number click
            if (!tvExpression.getText().toString().isEmpty() && tvExpression.getText().toString().endsWith("=")) {
                tvExpression.setText("");
                tvDisplay.setText(text);
                return;
            }
            
            if (tvDisplay.getText().toString().equals("0") || tvDisplay.getText().toString().equals("Error")) {
                tvDisplay.setText(text);
            } else {
                tvDisplay.append(text);
            }
        };

        int[] numberIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, 
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };
        for (int id : numberIds) {
            findViewById(id).setOnClickListener(numberClickListener);
        }

        findViewById(R.id.btnDot).setOnClickListener(v -> {
            tvDisplay.append(".");
        });

        findViewById(R.id.btnC).setOnClickListener(v -> {
            tvDisplay.setText("0");
            tvExpression.setText("");
            isBracketOpen = false;
        });
        
        findViewById(R.id.btnDelete).setOnClickListener(v -> {
            if (!tvExpression.getText().toString().isEmpty() && tvExpression.getText().toString().endsWith("=")) {
                tvExpression.setText("");
                return;
            }
            String text = tvDisplay.getText().toString();
            if (text.length() > 1) {
                // If ending with space (operator), remove 3 chars ( e.g. " + " )
                if (text.endsWith(" ")) {
                    tvDisplay.setText(text.substring(0, text.length() - 3));
                } else {
                    tvDisplay.setText(text.substring(0, text.length() - 1));
                }
            } else {
                tvDisplay.setText("0");
            }
        });
        
        findViewById(R.id.btnBrackets).setOnClickListener(v -> {
            if (!isBracketOpen) {
                if (tvDisplay.getText().toString().equals("0")) {
                    tvDisplay.setText("(");
                } else {
                    tvDisplay.append("(");
                }
                isBracketOpen = true;
            } else {
                tvDisplay.append(")");
                isBracketOpen = false;
            }
        });
        
        findViewById(R.id.btnPercent).setOnClickListener(v -> {
            calculateResult();
            String current = tvDisplay.getText().toString();
            if (!current.equals("Error") && !current.isEmpty()) {
                try {
                    double val = Double.parseDouble(current);
                    String formatted = ((val / 100) % 1 == 0) ? String.valueOf((long)(val / 100)) : String.valueOf(val / 100);
                    tvDisplay.setText(formatted);
                } catch (NumberFormatException ignored) {}
            }
        });

        View.OnClickListener operatorClickListener = v -> {
            Button btn = (Button) v;
            String operator = btn.getText().toString();
            String currentText = tvDisplay.getText().toString();
            
            // If result was just calculated, keep result and append operator
            if (!tvExpression.getText().toString().isEmpty() && tvExpression.getText().toString().endsWith("=")) {
                tvExpression.setText("");
            }
            
            if (currentText.equals("Error")) {
                tvDisplay.setText("0");
                currentText = "0";
            }
            
            // Map logic
            String displayOp = operator;
            if (operator.equals("*")) displayOp = "×";
            if (operator.equals("/")) displayOp = "÷";
            
            // Check if already ends with an operator, replace it
            if (currentText.endsWith(" + ") || currentText.endsWith(" - ") || currentText.endsWith(" × ") || currentText.endsWith(" ÷ ")) {
                tvDisplay.setText(currentText.substring(0, currentText.length() - 3) + " " + displayOp + " ");
                return;
            }
            
            tvDisplay.append(" " + displayOp + " ");
        };

        findViewById(R.id.btnPlus).setOnClickListener(operatorClickListener);
        findViewById(R.id.btnMinus).setOnClickListener(operatorClickListener);
        findViewById(R.id.btnMultiply).setOnClickListener(operatorClickListener);
        findViewById(R.id.btnDivide).setOnClickListener(operatorClickListener);

        findViewById(R.id.btnEquals).setOnClickListener(v -> {
            calculateResult();
        });
    }
    
    private void calculateResult() {
        String expression = tvDisplay.getText().toString().trim();
        if (expression.isEmpty() || expression.equals("Error")) return;
        
        // Remove trailing operators to prevent parsing errors
        while (expression.endsWith("+") || expression.endsWith("-") || expression.endsWith("×") || expression.endsWith("÷")) {
            expression = expression.substring(0, expression.length() - 1).trim();
        }
        
        if (expression.isEmpty()) return;
        
        try {
            double result = eval(expression);
            String historyEntry = expression + " = ";
            
            if (Double.isInfinite(result) || Double.isNaN(result)) {
                 tvDisplay.setText("Error");
                 historyList.add(historyEntry + "Error");
                 return;
            }

            String formattedResult = (result % 1 == 0) ? String.valueOf((long) result) : String.valueOf(result);
            tvExpression.setText(expression + " =");
            tvDisplay.setText(formattedResult);
            historyList.add(historyEntry + formattedResult);
        } catch (Exception e) {
            tvDisplay.setText("Error");
        }
    }

    public static double eval(final String str) {
        return new Object() {
            int pos = -1, ch;
            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }
            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }
            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < str.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                return x;
            }
            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if      (eat('+')) x += parseTerm(); // addition
                    else if (eat('-')) x -= parseTerm(); // subtraction
                    else return x;
                }
            }
            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if      (eat('×') || eat('*')) x *= parseFactor(); // multiplication
                    else if (eat('÷') || eat('/')) x /= parseFactor(); // division
                    else return x;
                }
            }
            double parseFactor() {
                if (eat('+')) return parseFactor(); // unary plus
                if (eat('-')) return -parseFactor(); // unary minus
                double x;
                int startPos = this.pos;
                if (eat('(')) { // parentheses
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') { // numbers
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected: " + (char)ch);
                }
                return x;
            }
        }.parse();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_history) {
            Intent intent = new Intent(this, HistoryActivity.class);
            startActivity(intent);
            return true;
        } else if (item.getItemId() == R.id.action_clear_history) {
            historyList.clear();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}