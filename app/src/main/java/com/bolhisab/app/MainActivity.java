
package com.bolhisab.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {

    LinearLayout root, entries;
    EditText amount, note, person;
    Spinner type;
    TextView balance;
    double total = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(20, 55, 43));
        getWindow().setNavigationBarColor(Color.rgb(20, 55, 43));

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 25, 22, 20);
        root.setBackgroundColor(Color.rgb(246, 247, 242));

        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(this);
        title.setText("BOL-HISAB");
        title.setTextSize(28);
        title.setTextColor(Color.rgb(20, 55, 43));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 15, 0, 8);
        page.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your simple daily hisab");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.GRAY);
        subtitle.setGravity(Gravity.CENTER);
        page.addView(subtitle);

        balance = new TextView(this);
        balance.setTextSize(25);
        balance.setTextColor(Color.WHITE);
        balance.setGravity(Gravity.CENTER);
        balance.setPadding(15, 25, 15, 25);
        balance.setBackgroundColor(Color.rgb(20, 55, 43));

        LinearLayout.LayoutParams cardParams =
            new LinearLayout.LayoutParams(-1, -2);
        cardParams.setMargins(0, 25, 0, 25);
        page.addView(balance, cardParams);

        TextView heading = new TextView(this);
        heading.setText("Add New Transaction");
        heading.setTextSize(20);
        heading.setTextColor(Color.BLACK);
        heading.setPadding(0, 5, 0, 15);
        page.addView(heading);

        type = new Spinner(this);
        String[] types = {
            "Income", "Expense", "Udhaar Given", "Udhaar Received"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, android.R.layout.simple_spinner_dropdown_item, types
        );
        type.setAdapter(adapter);
        page.addView(type);

        amount = field("Amount (₹)", true);
        page.addView(amount);

        person = field("Person name (optional)", false);
        page.addView(person);

        note = field("Description", false);
        page.addView(note);

        Button save = new Button(this);
        save.setText("SAVE TRANSACTION");
        save.setTextColor(Color.WHITE);
        save.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(20, 55, 43)
            )
        );

        LinearLayout.LayoutParams buttonParams =
            new LinearLayout.LayoutParams(-1, -2);
        buttonParams.setMargins(0, 15, 0, 25);
        page.addView(save, buttonParams);

        TextView historyTitle = new TextView(this);
        historyTitle.setText("Recent Transactions");
        historyTitle.setTextSize(20);
        historyTitle.setTextColor(Color.BLACK);
        historyTitle.setPadding(0, 10, 0, 12);
        page.addView(historyTitle);

        entries = new LinearLayout(this);
        entries.setOrientation(LinearLayout.VERTICAL);
        page.addView(entries);

        scroll.addView(page);
        root.addView(scroll);
        setContentView(root);

        save.setOnClickListener(v -> saveTransaction());

        loadTransactions();
    }

    EditText field(String hint, boolean numeric) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setSingleLine(true);
        input.setTextSize(16);
        input.setPadding(12, 10, 12, 10);

        if (numeric) {
            input.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                InputType.TYPE_NUMBER_FLAG_DECIMAL
            );
        }

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 8, 0, 8);
        input.setLayoutParams(params);

        return input;
    }

    void saveTransaction() {
        String amountText = amount.getText().toString().trim();

        if (amountText.isEmpty()) {
            amount.setError("Enter amount");
            return;
        }

        double value;

        try {
            value = Double.parseDouble(amountText);
        } catch (Exception e) {
            amount.setError("Invalid amount");
            return;
        }

        if (value <= 0) {
            amount.setError("Amount must be greater than zero");
            return;
        }

        try {
            JSONArray data = getSavedData();

            JSONObject item = new JSONObject();
            item.put("amount", value);
            item.put("type", type.getSelectedItem().toString());
            item.put("person", person.getText().toString());
            item.put("note", note.getText().toString());
            item.put("date", System.currentTimeMillis());

            data.put(item);

            getSharedPreferences("bol_hisab", MODE_PRIVATE)
                .edit()
                .putString("transactions", data.toString())
                .apply();

            amount.setText("");
            person.setText("");
            note.setText("");

            loadTransactions();

            Toast.makeText(
                this, "Transaction saved", Toast.LENGTH_SHORT
            ).show();

        } catch (Exception e) {
            Toast.makeText(
                this, "Could not save transaction", Toast.LENGTH_SHORT
            ).show();
        }
    }

    JSONArray getSavedData() {
        String saved = getSharedPreferences(
            "bol_hisab", MODE_PRIVATE
        ).getString("transactions", "[]");

        try {
            return new JSONArray(saved);
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    void loadTransactions() {
        JSONArray data = getSavedData();
        entries.removeAllViews();

        total = 0;

        for (int i = data.length() - 1; i >= 0; i--) {
            try {
                JSONObject item = data.getJSONObject(i);

                double value = item.getDouble("amount");
                String transactionType = item.getString("type");
                String description = item.optString("note");
                String personName = item.optString("person");

                if (transactionType.equals("Income") ||
                    transactionType.equals("Udhaar Received")) {
                    total += value;
                } else {
                    total -= value;
                }

                TextView row = new TextView(this);
                row.setText(
                    transactionType + "  ₹" + value +
                    "\n" + personName +
                    "\n" + description
                );
                row.setTextSize(15);
                row.setTextColor(Color.DKGRAY);
                row.setPadding(15, 15, 15, 15);
                row.setBackgroundColor(Color.WHITE);

                LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(-1, -2);
                params.setMargins(0, 5, 0, 5);

                entries.addView(row, params);

            } catch (Exception ignored) {
            }
        }

        balance.setText(
            "Net Cash Flow\n₹" + String.format("%.2f", total)
        );
    }
}
