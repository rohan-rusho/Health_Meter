package com.ulytrapyourttwero.healthmeter;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.*;
import android.widget.*;

public class CalorieFragment extends Fragment {
    EditText inputWeight, inputDuration;
    Spinner spinnerActivity;
    TextView textCalorieResult, textCalorieInfo;
    Button btnCalculate, btnReset, btnCopy, btnShare;

    public CalorieFragment() {}

    @Override public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_calorie, container, false);

        inputWeight = root.findViewById(R.id.inputWeightCalorie);
        inputDuration = root.findViewById(R.id.inputDurationCalorie);
        spinnerActivity = root.findViewById(R.id.spinnerActivityCalorie);
        textCalorieResult = root.findViewById(R.id.textCalorieResult);
        textCalorieInfo = root.findViewById(R.id.textCalorieInfo);
        btnCalculate = root.findViewById(R.id.btnCalculateCalorie);
        btnReset = root.findViewById(R.id.btnResetCalorie);
        btnCopy = root.findViewById(R.id.btnCopyCalorie);
        btnShare = root.findViewById(R.id.btnShareCalorie);

        btnCalculate.setOnClickListener(v -> calculate());
        btnReset.setOnClickListener(v -> reset());
        btnCopy.setOnClickListener(v -> copy());
        btnShare.setOnClickListener(v -> share());

        return root;
    }

    /*
      Calories burned (approx) using MET:
      kcal/min = (MET * 3.5 * weight_kg) / 200
      total kcal = kcal/min * duration_minutes
      Activity MET mapping:
        Walking = 3.5
        Running = 8.0
        Cycling = 7.5
        Light Exercise = 4.0
    */
    private double getMET(int idx) {
        switch (idx) {
            case 0: return 3.5;
            case 1: return 8.0;
            case 2: return 7.5;
            case 3: return 4.0;
        }
        return 3.5;
    }

    private void calculate() {
        String ws = inputWeight.getText().toString().trim();
        String ds = inputDuration.getText().toString().trim();
        if (ws.isEmpty() || ds.isEmpty()) { Toast.makeText(getContext(),"Enter weight & duration",Toast.LENGTH_SHORT).show(); return; }
        try {
            double weight = Double.parseDouble(ws);
            double duration = Double.parseDouble(ds);
            if (weight <= 0 || duration <= 0) { Toast.makeText(getContext(),"Values must be > 0",Toast.LENGTH_SHORT).show(); return; }
            int idx = spinnerActivity.getSelectedItemPosition();
            double met = getMET(idx);
            double kcalPerMin = (met * 3.5 * weight) / 200.0;
            double total = kcalPerMin * duration;
            textCalorieResult.setText(String.format("Calories burned: %.2f kcal", total));
            textCalorieInfo.setText(String.format("MET: %.2f  •  %.2f kcal/min", met, kcalPerMin));
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (Exception e) { Toast.makeText(getContext(),"Invalid input",Toast.LENGTH_SHORT).show(); }
    }

    private void reset() {
        inputWeight.setText("");
        inputDuration.setText("");
        spinnerActivity.setSelection(0);
        textCalorieResult.setText("Calories burned: --");
        textCalorieInfo.setText("");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }

    private void copy() {
        ClipboardManager cm = (ClipboardManager) getContext().getSystemService(getContext().CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("calorie", textCalorieResult.getText().toString()+"\n"+textCalorieInfo.getText().toString()));
        Toast.makeText(getContext(),"Copied",Toast.LENGTH_SHORT).show();
    }

    private void share() {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, textCalorieResult.getText().toString()+"\n"+textCalorieInfo.getText().toString());
        startActivity(Intent.createChooser(i,"Share via"));
    }
}
