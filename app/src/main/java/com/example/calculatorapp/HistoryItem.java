package com.example.calculatorapp;

public class HistoryItem {
    private String date;
    private String expression;
    private String result;

    public HistoryItem(String date, String expression, String result) {
        this.date = date;
        this.expression = expression;
        this.result = result;
    }

    public String getDate() {
        return date;
    }

    public String getExpression() {
        return expression;
    }

    public String getResult() {
        return result;
    }
}
