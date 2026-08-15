package com.example.calculatorapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.Menu;
import android.view.MenuItem;
import android.view.SoundEffectConstants;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.media.AudioManager;
import androidx.appcompat.app.AppCompatActivity;
import android.media.ToneGenerator;
import android.graphics.Color;
import android.widget.ImageView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import android.app.PictureInPictureParams;
import android.os.Build;
import android.util.Rational;
import androidx.core.view.GravityCompat;
import android.widget.PopupMenu;
import android.content.SharedPreferences;
import android.app.AlertDialog;
import android.widget.Switch;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;
    private TextView tvExpression;
    private View layoutNumberPad;
    private View layoutInlineHistory;
    private View layoutScientificTop;
    private View layoutScientificLeft;
    private ImageView iconHistory, iconMath, iconGrid, iconBackspace;
    private ListView lvInlineHistory;
    private boolean isBracketOpen = false;
    private boolean isEvaluated = false;
    private boolean isHistoryOpen = false;
    private ToneGenerator toneGen;
    
    private boolean isSoundEnabled;
    private SharedPreferences prefs;
    
    // Store history session
    public static ArrayList<HistoryItem> historyList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                me.weishu.reflection.Reflection.unseal(getBaseContext());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        setContentView(R.layout.activity_main);

        toneGen = new ToneGenerator(AudioManager.STREAM_MUSIC, 60);
        prefs = getSharedPreferences("CalcPrefs", MODE_PRIVATE);
        isSoundEnabled = prefs.getBoolean("button_sound", true);

        tvDisplay = findViewById(R.id.tvDisplay);
        tvExpression = findViewById(R.id.tvExpression);
        layoutNumberPad = findViewById(R.id.layoutNumberPad);
        layoutInlineHistory = findViewById(R.id.layoutInlineHistory);
        lvInlineHistory = findViewById(R.id.lvInlineHistory);
        layoutScientificTop = findViewById(R.id.layoutScientificTop);
        layoutScientificLeft = findViewById(R.id.layoutScientificLeft);
        
        iconHistory = findViewById(R.id.iconHistory);
        iconMath = findViewById(R.id.iconMath);
        iconGrid = findViewById(R.id.iconGrid);
        iconBackspace = findViewById(R.id.iconBackspace);
        
        if (getIntent() != null && getIntent().hasExtra("display")) {
            tvDisplay.setText(getIntent().getStringExtra("display"));
            tvExpression.setText(getIntent().getStringExtra("expression"));
        }

        View.OnClickListener clickListener = v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (isSoundEnabled && toneGen != null) toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 15);
            
            Button btn = (Button) v;
            String text = btn.getText().toString();
            handleInput(text);
        };

        int[] buttonIds = {
                R.id.btn0, R.id.btn00, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, 
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
                R.id.btnDot, R.id.btnPercent, R.id.btnPlus, R.id.btnMinus,
                R.id.btnMultiply, R.id.btnDivide
        };
        for (int id : buttonIds) {
            View btn = findViewById(id);
            if (btn != null) btn.setOnClickListener(clickListener);
        }

        // Scientific buttons
        int[] sciIds = {
            R.id.btnSin, R.id.btnCos, R.id.btnTan, R.id.btnLog, R.id.btnLn, 
            R.id.btnPi, R.id.btnSqrt, R.id.btnFact,
            R.id.btnRad, R.id.btnDeg, R.id.btnBracketOpen, R.id.btnBracketClose, 
            R.id.btnInv, R.id.btnPower, R.id.btnE
        };
        for (int id : sciIds) {
            View btn = findViewById(id);
            if (btn != null) btn.setOnClickListener(clickListener);
        }

        findViewById(R.id.btnC).setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (isSoundEnabled && toneGen != null) toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 15);
            tvExpression.setText("");
            tvDisplay.setText("0");
            isBracketOpen = false;
            isEvaluated = false;
        });

        findViewById(R.id.btnC).setOnLongClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            historyList.clear();
            return true;
        });
        
        View.OnClickListener deleteListener = v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (isSoundEnabled && toneGen != null) toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 15);
            
            if (isEvaluated) {
                tvExpression.setText("");
                tvDisplay.setText("0");
                isEvaluated = false;
                return;
            }
            String text = tvExpression.getText().toString();
            if (text.length() > 1) {
                if (text.endsWith(" ")) {
                    tvExpression.setText(text.substring(0, text.length() - 3));
                } else if (text.endsWith("sin") || text.endsWith("cos") || text.endsWith("tan") || text.endsWith("log")) {
                    tvExpression.setText(text.substring(0, text.length() - 3));
                } else if (text.endsWith("ln")) {
                    tvExpression.setText(text.substring(0, text.length() - 2));
                } else {
                    tvExpression.setText(text.substring(0, text.length() - 1));
                }
            } else {
                tvExpression.setText("");
                tvDisplay.setText("0");
            }
            liveEvaluate();
        };
        
        View.OnLongClickListener deleteLongListener = v -> {
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            tvExpression.setText("");
            tvDisplay.setText("0");
            isEvaluated = false;
            return true;
        };

        findViewById(R.id.btnDeletePad).setOnClickListener(deleteListener);
        findViewById(R.id.btnDeletePad).setOnLongClickListener(deleteLongListener);
        iconBackspace.setOnClickListener(deleteListener);
        iconBackspace.setOnLongClickListener(deleteLongListener);
        

        
        findViewById(R.id.btnEquals).setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (isSoundEnabled && toneGen != null) toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 15);
            finalizeResult();
        });

        // Icon row listeners
        ImageView iconCollapse = findViewById(R.id.iconCollapse);
        if (iconCollapse != null) {
            iconCollapse.setOnClickListener(v -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !android.provider.Settings.canDrawOverlays(this)) {
                    Intent intent = new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            android.net.Uri.parse("package:" + getPackageName()));
                    startActivityForResult(intent, 1234);
                    android.widget.Toast.makeText(this, "Please allow 'Display over other apps' to use the floating calculator.", android.widget.Toast.LENGTH_LONG).show();
                } else {
                    Intent intent = new Intent(MainActivity.this, FloatingCalculatorService.class);
                    intent.putExtra("display", tvDisplay.getText().toString());
                    intent.putExtra("expression", tvExpression.getText().toString());
                    startService(intent);
                    finish();
                }
            });
        }
        
        ImageView iconMore = findViewById(R.id.iconMore);
        if (iconMore != null) {
            iconMore.setOnClickListener(v -> {
                android.view.ContextThemeWrapper wrapper = new android.view.ContextThemeWrapper(MainActivity.this, androidx.appcompat.R.style.Theme_AppCompat_Light);
                PopupMenu popup = new PopupMenu(wrapper, v);
                popup.getMenu().add("History");
                popup.getMenu().add("Settings");
                popup.setOnMenuItemClickListener(item -> {
                    if (item.getTitle().equals("History")) {
                        toggleHistory();
                    } else if (item.getTitle().equals("Settings")) {
                        showSettingsDialog();
                    }
                    return true;
                });
                popup.show();
            });
        }
        
        iconHistory.setOnClickListener(v -> toggleHistory());
        
        iconMath.setOnClickListener(v -> {
            if (layoutScientificTop.getVisibility() == View.VISIBLE) {
                layoutScientificTop.setVisibility(View.GONE);
                layoutScientificLeft.setVisibility(View.GONE);
                iconMath.setImageResource(R.drawable.ic_math_symbols);
            } else {
                layoutScientificTop.setVisibility(View.VISIBLE);
                layoutScientificLeft.setVisibility(View.VISIBLE);
                iconMath.setImageResource(R.drawable.ic_math_basic);
            }
        });
        
        iconGrid.setOnClickListener(v -> {
            startActivity(new Intent(this, UnitConverterActivity.class));
        });
        
        findViewById(R.id.btnClearInlineHistory).setOnClickListener(v -> {
            historyList.clear();
            toggleHistory();
            toggleHistory(); // to refresh view
        });
    }

    private void showSettingsDialog() {
        startActivity(new Intent(this, SettingsActivity.class));
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (prefs != null) {
            isSoundEnabled = prefs.getBoolean("button_sound", true);
        }
    }

    private void toggleHistory() {
        isHistoryOpen = !isHistoryOpen;
        if (isHistoryOpen) {
            layoutNumberPad.setVisibility(View.GONE);
            layoutInlineHistory.setVisibility(View.VISIBLE);
            iconHistory.setColorFilter(Color.parseColor("#4285F4"));
            
            // Populate list
            List<HistoryItem> reversedHistory = new ArrayList<>(historyList);
            Collections.reverse(reversedHistory);
            HistoryAdapter adapter = new HistoryAdapter(this, reversedHistory);
            lvInlineHistory.setAdapter(adapter);
        } else {
            layoutNumberPad.setVisibility(View.VISIBLE);
            layoutInlineHistory.setVisibility(View.GONE);
            iconHistory.setColorFilter(Color.parseColor("#555555"));
        }
    }
    
    @Override
    public void onPictureInPictureModeChanged(boolean isInPictureInPictureMode, android.content.res.Configuration newConfig) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig);
        
        View collapseIcon = findViewById(R.id.iconCollapse);
        if (collapseIcon != null) {
            ((View)collapseIcon.getParent()).setVisibility(isInPictureInPictureMode ? View.GONE : View.VISIBLE);
        }
        
        float displayScale = isInPictureInPictureMode ? 0.45f : 1f;
        float btnScale = isInPictureInPictureMode ? 0.45f : 1f;
        
        tvDisplay.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 56f * displayScale);
        tvExpression.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 22f * displayScale);
        
        int margin = isInPictureInPictureMode ? 1 : (int)(6 * getResources().getDisplayMetrics().density);
        
        int[] numBtns = {R.id.btn0, R.id.btn00, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot};
        for (int id : numBtns) {
            Button b = findViewById(id);
            if (b != null) {
                b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 32f * btnScale);
                android.view.ViewGroup.MarginLayoutParams lp = (android.view.ViewGroup.MarginLayoutParams) b.getLayoutParams();
                lp.setMargins(margin, margin, margin, margin);
                b.setLayoutParams(lp);
            }
        }
        
        int[] opBtns = {R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide, R.id.btnEquals, R.id.btnC, R.id.btnPercent, R.id.btnDeletePad};
        for (int id : opBtns) {
            Button b = findViewById(id);
            if (b != null) {
                b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 24f * btnScale);
                android.view.ViewGroup.MarginLayoutParams lp = (android.view.ViewGroup.MarginLayoutParams) b.getLayoutParams();
                lp.setMargins(margin, margin, margin, margin);
                b.setLayoutParams(lp);
            }
        }
        
        View root = tvDisplay.getRootView();
        int pad = isInPictureInPictureMode ? 2 : (int)(16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (toneGen != null) {
            toneGen.release();
            toneGen = null;
        }
    }

    private void handleInput(String text) {
        if (isEvaluated) {
            isEvaluated = false;
            if (!isOperator(text)) {
                tvExpression.setText("");
            }
        }
        
        String current = tvExpression.getText().toString();
        String displayOp = text;
        if (text.equals("*")) displayOp = "×";
        if (text.equals("/")) displayOp = "÷";

        if (isOperator(text)) {
            if (current.isEmpty()) {
                current = tvDisplay.getText().toString();
                if (current.equals("Error")) current = "0";
                tvExpression.setText(current);
            }
            
            if (current.endsWith(" + ") || current.endsWith(" - ") || current.endsWith(" × ") || current.endsWith(" ÷ ")) {
                tvExpression.setText(current.substring(0, current.length() - 3) + " " + displayOp + " ");
            } else {
                tvExpression.append(" " + displayOp + " ");
            }
        } else if (text.equals("sin") || text.equals("cos") || text.equals("tan") || text.equals("log") || text.equals("ln") || text.equals("√")) {
            tvExpression.append(text + "(");
            isBracketOpen = true;
        } else if (text.equals("x²")) {
            tvExpression.append("^2");
        } else {
            tvExpression.append(displayOp);
        }
        liveEvaluate();
    }

    private boolean isOperator(String op) {
        return op.equals("+") || op.equals("-") || op.equals("x") || op.equals("×") || op.equals("÷") || op.equals("*") || op.equals("/");
    }

    private boolean isSingleNumber(String expr) {
        try {
            Double.parseDouble(expr);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void liveEvaluate() {
        String expression = tvExpression.getText().toString().trim();
        if (expression.isEmpty()) {
            tvDisplay.setText("");
            return;
        }
        
        String cleanExpression = preprocessExpression(expression);
        
        try {
            double result = eval(cleanExpression);
            if (!Double.isInfinite(result) && !Double.isNaN(result)) {
                String formattedResult = (result % 1 == 0) ? String.valueOf((long) result) : String.valueOf(result);
                if (isSingleNumber(cleanExpression)) {
                    tvDisplay.setText("");
                } else {
                    tvDisplay.setText(formattedResult);
                }
            }
        } catch (Exception ignored) {
            // Live eval shouldn't show Error for incomplete expressions
        }
    }

    private void finalizeResult() {
        String expression = tvExpression.getText().toString().trim();
        if (expression.isEmpty()) return;

        String cleanExpression = preprocessExpression(expression);
        
        try {
            double result = eval(cleanExpression);
            String currentDate = new SimpleDateFormat("yyyy.MM.dd", Locale.getDefault()).format(new Date());
            
            if (Double.isInfinite(result) || Double.isNaN(result)) {
                 tvDisplay.setText("Error");
                 historyList.add(new HistoryItem(currentDate, expression, "=Error"));
                 isEvaluated = true;
                 return;
            }

            String formattedResult = (result % 1 == 0) ? String.valueOf((long) result) : String.valueOf(result);
            tvExpression.setText(formattedResult);
            tvDisplay.setText("");
            historyList.add(new HistoryItem(currentDate, expression, "=" + formattedResult));
            isEvaluated = true;
        } catch (Exception e) {
            tvExpression.setText("Error");
            tvDisplay.setText("");
            isEvaluated = true;
        }
    }

    private String preprocessExpression(String expr) {
        expr = expr.replace("x", "*").replace("×", "*").replace("÷", "/").replace("π", String.valueOf(Math.PI));
        
        // Remove trailing operators for parsing safety
        while (expr.endsWith("+") || expr.endsWith("-") || expr.endsWith("*") || expr.endsWith("/")) {
            expr = expr.substring(0, expr.length() - 1).trim();
        }

        // Percentage preprocessing: e.g. 500 + 10% -> 500 + (500*10/100)
        // Simplified version: just replace X% with X/100 for now if standalone. 
        // Real logic for A + B% requires complex parsing. We'll do a basic regex for A + B%.
        Pattern p = Pattern.compile("([\\d.]+)\\s*([+\\-])\\s*([\\d.]+)%");
        Matcher m = p.matcher(expr);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            double a = Double.parseDouble(m.group(1));
            String op = m.group(2);
            double b = Double.parseDouble(m.group(3));
            double replacement = op.equals("+") ? (a + (a * b / 100)) : (a - (a * b / 100));
            m.appendReplacement(sb, String.valueOf(replacement));
        }
        m.appendTail(sb);
        expr = sb.toString();
        
        // Handle standalone percentages
        expr = expr.replaceAll("([\\d.]+)%", "($1/100)");

        return expr;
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
                    if      (eat('*')) x *= parseFactor(); // multiplication
                    else if (eat('/')) x /= parseFactor(); // division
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
                } else if (ch >= 'a' && ch <= 'z' || ch == '√' || ch == 'π') { // functions and constants
                    while (ch >= 'a' && ch <= 'z' || ch == '√' || ch == 'π') nextChar();
                    String func = str.substring(startPos, this.pos);
                    if (func.equals("e")) {
                        x = Math.E;
                        return x;
                    }
                    if (func.equals("π")) {
                        x = Math.PI;
                        return x;
                    }
                    x = parseFactor();
                    if (func.equals("sin")) x = Math.sin(Math.toRadians(x));
                    else if (func.equals("cos")) x = Math.cos(Math.toRadians(x));
                    else if (func.equals("tan")) x = Math.tan(Math.toRadians(x));
                    else if (func.equals("log")) x = Math.log10(x);
                    else if (func.equals("ln")) x = Math.log(x);
                    else if (func.equals("sqrt") || func.equals("√")) x = Math.sqrt(x);
                    else x = 0; // Ignore unknown functions like rad/deg for now to prevent crashes
                } else {
                    throw new RuntimeException("Unexpected: " + (char)ch);
                }
                if (eat('^')) x = Math.pow(x, parseFactor()); // exponentiation
                if (eat('!')) {
                    double fact = 1;
                    for (int i = 1; i <= (int) x; i++) fact *= i;
                    x = fact;
                }
                return x;
            }
        }.parse();
    }

    @Override
    public void onBackPressed() {
        if (isHistoryOpen) {
            toggleHistory();
        } else {
            super.onBackPressed();
        }
    }
}