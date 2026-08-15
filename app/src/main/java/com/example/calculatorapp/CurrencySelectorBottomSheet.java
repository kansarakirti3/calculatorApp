package com.example.calculatorapp;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import java.util.ArrayList;
import java.util.List;

public class CurrencySelectorBottomSheet extends BottomSheetDialogFragment {

    private RecyclerView rvCurrencies;
    private CurrencyAdapter adapter;
    private List<CurrencyItem> allCurrencies;
    private OnCurrencySelectedListener listener;

    public interface OnCurrencySelectedListener {
        void onCurrencySelected(CurrencyItem item);
    }

    public void setOnCurrencySelectedListener(OnCurrencySelectedListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        dialog.setOnShowListener(d -> {
            BottomSheetDialog bottomSheetDialog = (BottomSheetDialog) d;
            View bottomSheetInternal = bottomSheetDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheetInternal != null) {
                // Ensure the bottom sheet background is transparent so our custom rounded background shows
                bottomSheetInternal.setBackgroundResource(android.R.color.transparent);
            }
        });
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_currency_selector, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        View root = view.findViewById(R.id.bottom_sheet_root);

        view.findViewById(R.id.tvCancel).setOnClickListener(v -> dismiss());

        rvCurrencies = view.findViewById(R.id.rvCurrencies);
        rvCurrencies.setLayoutManager(new LinearLayoutManager(getContext()));

        setupCurrencies();

        adapter = new CurrencyAdapter(allCurrencies, item -> {
            if (listener != null) listener.onCurrencySelected(item);
            dismiss();
        });
        rvCurrencies.setAdapter(adapter);

        EditText etSearch = view.findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        setupAlphabetIndex(view);
    }

    private void filter(String query) {
        List<CurrencyItem> filteredList = new ArrayList<>();
        for (CurrencyItem item : allCurrencies) {
            if (item.getName().toLowerCase().contains(query.toLowerCase()) || 
                item.getCode().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(item);
            }
        }
        adapter.updateList(filteredList);
    }

    private void setupAlphabetIndex(View view) {
        android.widget.LinearLayout llAlphabetIndex = view.findViewById(R.id.llAlphabetIndex);
        if (llAlphabetIndex == null) return;
        
        llAlphabetIndex.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN || action == android.view.MotionEvent.ACTION_MOVE) {
                v.getParent().requestDisallowInterceptTouchEvent(true);
            } else if (action == android.view.MotionEvent.ACTION_UP || action == android.view.MotionEvent.ACTION_CANCEL) {
                v.getParent().requestDisallowInterceptTouchEvent(false);
            }

            float y = event.getY();
            android.widget.LinearLayout layout = (android.widget.LinearLayout) v;
            for (int i = 0; i < layout.getChildCount(); i++) {
                View child = layout.getChildAt(i);
                if (y >= child.getTop() && y <= child.getBottom()) {
                    if (child instanceof android.widget.TextView) {
                        String letter = ((android.widget.TextView) child).getText().toString();
                        scrollToLetter(letter);
                    }
                    break;
                }
            }
            return true;
        });
    }

    private void scrollToLetter(String letter) {
        if (adapter == null || rvCurrencies == null) return;
        List<CurrencyItem> currentList = adapter.getCurrentList(); // Need to add this to adapter
        for (int i = 0; i < currentList.size(); i++) {
            if (currentList.get(i).getName().toUpperCase().startsWith(letter)) {
                ((LinearLayoutManager)rvCurrencies.getLayoutManager()).scrollToPositionWithOffset(i, 0);
                break;
            }
        }
    }

    private void setupCurrencies() {
        allCurrencies = new ArrayList<>();
        allCurrencies.add(new CurrencyItem("Algerian Dinar", "DZD"));
        allCurrencies.add(new CurrencyItem("Argentine Peso", "ARS"));
        allCurrencies.add(new CurrencyItem("Australian Dollar", "AUD"));
        allCurrencies.add(new CurrencyItem("Bahrain Dinar", "BHD"));
        allCurrencies.add(new CurrencyItem("Belarus Ruble", "BYN"));
        allCurrencies.add(new CurrencyItem("Brazilian Real", "BRL"));
        allCurrencies.add(new CurrencyItem("Brunei Ringgit", "BND"));
        allCurrencies.add(new CurrencyItem("Bulgarian Lev", "BGN"));
        allCurrencies.add(new CurrencyItem("Cambodian Riel", "KHR"));
        allCurrencies.add(new CurrencyItem("Canadian Dollar", "CAD"));
        allCurrencies.add(new CurrencyItem("Chilean Peso", "CLP"));
        allCurrencies.add(new CurrencyItem("Chinese Yuan", "CNY"));
        allCurrencies.add(new CurrencyItem("Colombian Peso", "COP"));
        allCurrencies.add(new CurrencyItem("Costa Rican Colon", "CRC"));
        allCurrencies.add(new CurrencyItem("Czech Crown", "CZK"));
        allCurrencies.add(new CurrencyItem("Danish Krone", "DKK"));
        allCurrencies.add(new CurrencyItem("Egyptian Pound", "EGP"));
        allCurrencies.add(new CurrencyItem("Euro", "EUR"));
        allCurrencies.add(new CurrencyItem("Hong Kong Dollar", "HKD"));
        allCurrencies.add(new CurrencyItem("Hungarian Forint", "HUF"));
        allCurrencies.add(new CurrencyItem("Icelandic Krona", "ISK"));
        allCurrencies.add(new CurrencyItem("Indian Rupee", "INR"));
        allCurrencies.add(new CurrencyItem("Indonesian Rupiah", "IDR"));
        allCurrencies.add(new CurrencyItem("Iranian Rial", "IRR"));
        allCurrencies.add(new CurrencyItem("Iraqi Dinar", "IQD"));
        allCurrencies.add(new CurrencyItem("Israel New Shekel", "ILS"));
        allCurrencies.add(new CurrencyItem("Japanese Yen", "JPY"));
        allCurrencies.add(new CurrencyItem("Jordanian Dinar", "JOD"));
        allCurrencies.add(new CurrencyItem("Kazakhstani Tenge", "KZT"));
        allCurrencies.add(new CurrencyItem("Kenya Shilling", "KES"));
        allCurrencies.add(new CurrencyItem("Kuwaiti Dinar", "KWD"));
        allCurrencies.add(new CurrencyItem("Kyat", "MMK"));
        allCurrencies.add(new CurrencyItem("Lao Kip", "LAK"));
        allCurrencies.add(new CurrencyItem("Lebanese Pound", "LBP"));
        allCurrencies.add(new CurrencyItem("Macau Pataca", "MOP"));
        allCurrencies.add(new CurrencyItem("Malaysian Ringgit", "MYR"));
        allCurrencies.add(new CurrencyItem("Mexican Peso", "MXN"));
        allCurrencies.add(new CurrencyItem("Moldovan Leu", "MDL"));
        allCurrencies.add(new CurrencyItem("Moroccan Dirham", "MAD"));
        allCurrencies.add(new CurrencyItem("Naira", "NGN"));
        allCurrencies.add(new CurrencyItem("Nepalese Rupee", "NPR"));
        allCurrencies.add(new CurrencyItem("New Taiwan dollar", "TWD"));
        allCurrencies.add(new CurrencyItem("New Zealand Dollar", "NZD"));
        allCurrencies.add(new CurrencyItem("Norwegian Krone", "NOK"));
        allCurrencies.add(new CurrencyItem("Omani Rial", "OMR"));
        allCurrencies.add(new CurrencyItem("Pakistani Rupee", "PKR"));
        allCurrencies.add(new CurrencyItem("Philippine Peso", "PHP"));
        allCurrencies.add(new CurrencyItem("Polish Zloty", "PLN"));
        allCurrencies.add(new CurrencyItem("Pound Sterling", "GBP"));
        allCurrencies.add(new CurrencyItem("Qatari Riyal", "QAR"));
        allCurrencies.add(new CurrencyItem("Romanian Leu", "RON"));
        allCurrencies.add(new CurrencyItem("Russian Ruble", "RUB"));
        allCurrencies.add(new CurrencyItem("Saudi Riyal", "SAR"));
        allCurrencies.add(new CurrencyItem("Singapore Dollar", "SGD"));
        allCurrencies.add(new CurrencyItem("South African Rand", "ZAR"));
        allCurrencies.add(new CurrencyItem("Sri Lanka Rupee", "LKR"));
        allCurrencies.add(new CurrencyItem("Swedish Krona", "SEK"));
        allCurrencies.add(new CurrencyItem("Swiss Franc", "CHF"));
        allCurrencies.add(new CurrencyItem("Syrian Pound", "SYP"));
        allCurrencies.add(new CurrencyItem("Taka", "BDT"));
        allCurrencies.add(new CurrencyItem("Tanzania Shilling", "TZS"));
        allCurrencies.add(new CurrencyItem("Thai Baht", "THB"));
        allCurrencies.add(new CurrencyItem("Tunisian Dinar", "TND"));
        allCurrencies.add(new CurrencyItem("Turkish Lira", "TRY"));
        allCurrencies.add(new CurrencyItem("UAE Dirham", "AED"));
        allCurrencies.add(new CurrencyItem("Uganda Shilling", "UGX"));
        allCurrencies.add(new CurrencyItem("Ukrainian Hryvnia", "UAH"));
        allCurrencies.add(new CurrencyItem("US Dollar", "USD"));
        allCurrencies.add(new CurrencyItem("Uzbekistani Som", "UZS"));
        allCurrencies.add(new CurrencyItem("Vietnamese Dong", "VND"));
        allCurrencies.add(new CurrencyItem("Won", "KRW"));
        allCurrencies.add(new CurrencyItem("Zambian Kwacha", "ZMW"));
    }
}
