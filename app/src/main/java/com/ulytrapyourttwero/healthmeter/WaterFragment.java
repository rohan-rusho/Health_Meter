package com.ulytrapyourttwero.healthmeter;


import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.*;
import android.widget.*;

public class WaterFragment extends Fragment {
    EditText inputWeight;
    TextView textWaterResult, textWaterInfo;
    Button btnCalculate, btnReset, btnCopy, btnShare;

    public WaterFragment() {}

    @Override public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_water, container, false);

        inputWeight = root.findViewById(R.id.inputWeightWater);
        textWaterResult = root.findViewById(R.id.textWaterResult);
        textWaterInfo = root.findViewById(R.id.textWaterInfo);
        btnCalculate = root.findViewById(R.id.btnCalculateWater);
        btnReset = root.findViewById(R.id.btnResetWater);
        btnCopy = root.findViewById(R.id.btnCopyWater);
        btnShare = root.findViewById(R.id.btnShareWater);

        btnCalculate.setOnClickListener(v -> calculate());
        btnReset.setOnClickListener(v -> reset());
        btnCopy.setOnClickListener(v -> copy());
        btnShare.setOnClickListener(v -> share());

        return root;
    }

    // Simple guideline: 35 ml per kg body weight
    private void calculate() {
        String ws = inputWeight.getText().toString().trim();
        if (ws.isEmpty()) { Toast.makeText(getContext(),"Enter weight",Toast.LENGTH_SHORT).show(); return; }
        try {
            double weight = Double.parseDouble(ws);
            if (weight <= 0) { Toast.makeText(getContext(),"Weight must be > 0",Toast.LENGTH_SHORT).show(); return; }
            double ml = weight * 35.0;
            double liters = ml / 1000.0;
            textWaterResult.setText(String.format("Recommended: %.0f ml (%.2f L)", ml, liters));
            textWaterInfo.setText("Guideline: 35 ml per kg");
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (Exception e) { Toast.makeText(getContext(),"Invalid input",Toast.LENGTH_SHORT).show(); }
    }

    private void reset() {
        inputWeight.setText("");
        textWaterResult.setText("Water: --");
        textWaterInfo.setText("");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }

    private void copy() {
        ClipboardManager cm = (ClipboardManager) getContext().getSystemService(getContext().CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("water", textWaterResult.getText().toString() + "\n" + textWaterInfo.getText().toString()));
        Toast.makeText(getContext(),"Copied",Toast.LENGTH_SHORT).show();
    }

    private void share() {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, textWaterResult.getText().toString() + "\n" + textWaterInfo.getText().toString());
        startActivity(Intent.createChooser(i,"Share via"));
    }
}
