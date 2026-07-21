package com.example.calculatorapp;

import android.content.Context;
import android.util.AttributeSet;

public class SquareButton extends androidx.appcompat.widget.AppCompatButton {

    public SquareButton(Context context) {
        super(context);
    }

    public SquareButton(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SquareButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // Force the height to be equal to the width
        super.onMeasure(widthMeasureSpec, widthMeasureSpec);
    }
}
