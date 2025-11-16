package com.ulytrapyourttwero.healthmeter;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.*;
import android.widget.*;

public class BMIFragment extends Fragment {
    EditText inputWeight, inputHeight;
    TextView textBMIResult, textBMIInfo;
    Button btnCalculate, btnReset, btnCopy, btnShare;

    public BMIFragment() {}

    @Override public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_bmi, container, false);

        inputWeight = root.findViewById(R.id.inputWeightBMI);
        inputHeight = root.findViewById(R.id.inputHeightBMI);
        textBMIResult = root.findViewById(R.id.textBMIResult);
        textBMIInfo = root.findViewById(R.id.textBMIInfo);
        btnCalculate = root.findViewById(R.id.btnCalculateBMI);
        btnReset = root.findViewById(R.id.btnResetBMI);
        btnCopy = root.findViewById(R.id.btnCopyBMI);
        btnShare = root.findViewById(R.id.btnShareBMI);

        btnCalculate.setOnClickListener(v -> calculate());
        btnReset.setOnClickListener(v -> reset());
        btnCopy.setOnClickListener(v -> copy());
        btnShare.setOnClickListener(v -> share());

        return root;
    }

    private void calculate() {
        String ws = inputWeight.getText().toString().trim();
        String hs = inputHeight.getText().toString().trim();
        if (ws.isEmpty() || hs.isEmpty()) { Toast.makeText(getContext(),"Enter weight & height",Toast.LENGTH_SHORT).show(); return; }
        try {
            double weight = Double.parseDouble(ws);
            double heightCm = Double.parseDouble(hs);
            if (heightCm <= 0 || weight <= 0) { Toast.makeText(getContext(),"Values must be > 0",Toast.LENGTH_SHORT).show(); return; }
            double heightM = heightCm / 100.0;
            double bmi = weight / (heightM * heightM);
            String cat;
            if (bmi < 18.5) cat = "Underweight";
            else if (bmi < 25) cat = "Normal";
            else if (bmi < 30) cat = "Overweight";
            else cat = "Obese";

            textBMIResult.setText(String.format("BMI: %.2f", bmi));
            textBMIInfo.setText("Category: " + cat);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (Exception e) { Toast.makeText(getContext(),"Invalid input",Toast.LENGTH_SHORT).show(); }
    }

    private void reset() {
        inputWeight.setText("");
        inputHeight.setText("");
        textBMIResult.setText("BMI: --");
        textBMIInfo.setText("");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }

    private void copy() {
        ClipboardManager cm = (ClipboardManager) getContext().getSystemService(getContext().CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("bmi", textBMIResult.getText().toString() + "\n" + textBMIInfo.getText().toString()));
        Toast.makeText(getContext(),"Copied",Toast.LENGTH_SHORT).show();
    }

    private void share() {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, textBMIResult.getText().toString() + "\n" + textBMIInfo.getText().toString());
        startActivity(Intent.createChooser(i,"Share via"));
    }
}
