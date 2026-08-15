package com.example.calculatorapp;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FloatingCalculatorService extends Service {

    private WindowManager windowManager;
    private View floatingView;
    private WindowManager.LayoutParams params;
    
    private TextView tvDisplay;
    private TextView tvExpression;
    private boolean isEvaluated = false;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String display = intent.getStringExtra("display");
            String expression = intent.getStringExtra("expression");
            if (display != null && tvDisplay != null) tvDisplay.setText(display);
            if (expression != null && tvExpression != null) tvExpression.setText(expression);
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        floatingView = LayoutInflater.from(this).inflate(R.layout.layout_floating, null);

        int layoutFlag;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            layoutFlag = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            layoutFlag = WindowManager.LayoutParams.TYPE_PHONE;
        }

        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutFlag,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 100;
        params.y = 200;

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        windowManager.addView(floatingView, params);

        setupUI();
        setupDragging();
    }

    private void setupDragging() {
        View titleBar = floatingView.findViewById(R.id.floatingTitleBar);
        titleBar.setOnTouchListener(new View.OnTouchListener() {
            private int initialX;
            private int initialY;
            private float initialTouchX;
            private float initialTouchY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        windowManager.updateViewLayout(floatingView, params);
                        return true;
                }
                return false;
            }
        });
    }

    private void setupUI() {
        tvDisplay = floatingView.findViewById(R.id.tvFloatingDisplay);
        tvExpression = floatingView.findViewById(R.id.tvFloatingExpression);

        floatingView.findViewById(R.id.btnClose).setOnClickListener(v -> stopSelf());
        
        floatingView.findViewById(R.id.btnExpand).setOnClickListener(v -> {
            Intent intent = new Intent(FloatingCalculatorService.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.putExtra("display", tvDisplay.getText().toString());
            intent.putExtra("expression", tvExpression.getText().toString());
            startActivity(intent);
            stopSelf();
        });

        int[] numBtns = {R.id.btnF_0, R.id.btnF_1, R.id.btnF_2, R.id.btnF_3, R.id.btnF_4, 
                         R.id.btnF_5, R.id.btnF_6, R.id.btnF_7, R.id.btnF_8, R.id.btnF_9, 
                         R.id.btnF_00, R.id.btnF_Dot};
        for (int id : numBtns) {
            Button b = floatingView.findViewById(id);
            if (b != null) {
                b.setOnClickListener(v -> handleInput(b.getText().toString()));
            }
        }

        int[] opBtns = {R.id.btnF_Add, R.id.btnF_Sub, R.id.btnF_Mul, R.id.btnF_Div};
        for (int id : opBtns) {
            Button b = floatingView.findViewById(id);
            if (b != null) {
                b.setOnClickListener(v -> handleInput(b.getText().toString()));
            }
        }

        floatingView.findViewById(R.id.btnF_Eq).setOnClickListener(v -> finalizeResult());
        
        floatingView.findViewById(R.id.btnF_AC).setOnClickListener(v -> {
            tvExpression.setText("");
            tvDisplay.setText("0");
            isEvaluated = false;
        });
        
        floatingView.findViewById(R.id.btnF_Del).setOnClickListener(v -> {
            if (isEvaluated) {
                tvExpression.setText("");
                tvDisplay.setText("0");
                isEvaluated = false;
                return;
            }
            String text = tvExpression.getText().toString();
            if (text.length() > 0) {
                tvExpression.setText(text.substring(0, text.length() - 1));
            }
            liveEvaluate();
        });
    }

    private void handleInput(String text) {
        if (isEvaluated) {
            isEvaluated = false;
            if (!isOperator(text)) {
                tvExpression.setText("");
            }
        }
        
        String current = tvExpression.getText().toString();
        if (isOperator(text)) {
            if (current.isEmpty()) {
                current = tvDisplay.getText().toString();
                if (current.equals("Error")) current = "0";
                tvExpression.setText(current);
            }
            if (current.endsWith("+") || current.endsWith("-") || current.endsWith("×") || current.endsWith("÷")) {
                tvExpression.setText(current.substring(0, current.length() - 1) + text);
            } else {
                tvExpression.append(text);
            }
        } else {
            tvExpression.append(text);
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
            double result = MainActivity.eval(cleanExpression);
            if (!Double.isInfinite(result) && !Double.isNaN(result)) {
                String formattedResult = (result % 1 == 0) ? String.valueOf((long) result) : String.valueOf(result);
                if (isSingleNumber(cleanExpression)) {
                    tvDisplay.setText("");
                } else {
                    tvDisplay.setText(formattedResult);
                }
            }
        } catch (Exception ignored) {}
    }

    private void finalizeResult() {
        String expression = tvExpression.getText().toString().trim();
        if (expression.isEmpty()) return;
        String cleanExpression = preprocessExpression(expression);
        try {
            double result = MainActivity.eval(cleanExpression);
            String currentDate = new SimpleDateFormat("yyyy.MM.dd", Locale.getDefault()).format(new Date());
            
            if (Double.isInfinite(result) || Double.isNaN(result)) {
                 tvDisplay.setText("Error");
                 MainActivity.historyList.add(new HistoryItem(currentDate, expression, "=Error"));
                 isEvaluated = true;
                 return;
            }
            String formattedResult = (result % 1 == 0) ? String.valueOf((long) result) : String.valueOf(result);
            tvExpression.setText(formattedResult);
            tvDisplay.setText("");
            if (MainActivity.historyList != null) {
                MainActivity.historyList.add(new HistoryItem(currentDate, expression, "=" + formattedResult));
            }
            isEvaluated = true;
        } catch (Exception e) {
            tvExpression.setText("Error");
            tvDisplay.setText("");
            isEvaluated = true;
        }
    }

    private String preprocessExpression(String expr) {
        expr = expr.replace("x", "*").replace("×", "*").replace("÷", "/");
        while (expr.endsWith("+") || expr.endsWith("-") || expr.endsWith("*") || expr.endsWith("/")) {
            expr = expr.substring(0, expr.length() - 1).trim();
        }
        return expr;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (floatingView != null) windowManager.removeView(floatingView);
    }
}
