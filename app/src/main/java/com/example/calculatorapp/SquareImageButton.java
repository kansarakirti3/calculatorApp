package com.example.calculatorapp;

import android.content.Context;
import android.util.AttributeSet;

public class SquareImageButton extends androidx.appcompat.widget.AppCompatImageButton {

    public SquareImageButton(Context context) {
        super(context);
    }

    public SquareImageButton(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SquareImageButton(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // Force the height to be equal to the width
        super.onMeasure(widthMeasureSpec, widthMeasureSpec);
    }
}
