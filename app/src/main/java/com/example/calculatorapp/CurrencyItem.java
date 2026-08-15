package com.example.calculatorapp;

public class CurrencyItem {
    private String name;
    private String code;

    public CurrencyItem(String name, String code) {
        this.name = name;
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }
}
