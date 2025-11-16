package com.ulytrapyourttwero.healthmeter;


import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.*;
import android.widget.*;

public class IdealFragment extends Fragment {
    EditText inputHeight;
    Spinner spinnerGender;
    TextView textIdealResult, textIdealInfo;
    Button btnCalculate, btnReset, btnCopy, btnShare;

    public IdealFragment() {}

    @Override public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_ideal, container, false);

        inputHeight = root.findViewById(R.id.inputHeightIdeal);
        spinnerGender = root.findViewById(R.id.spinnerGenderIdeal);
        textIdealResult = root.findViewById(R.id.textIdealResult);
        textIdealInfo = root.findViewById(R.id.textIdealInfo);
        btnCalculate = root.findViewById(R.id.btnCalculateIdeal);
        btnReset = root.findViewById(R.id.btnResetIdeal);
        btnCopy = root.findViewById(R.id.btnCopyIdeal);
        btnShare = root.findViewById(R.id.btnShareIdeal);

        btnCalculate.setOnClickListener(v -> calculate());
        btnReset.setOnClickListener(v -> reset());
        btnCopy.setOnClickListener(v -> copy());
        btnShare.setOnClickListener(v -> share());

        return root;
    }

    // Uses Devine formula: base for 5ft (152.4 cm) then +2.3kg per inch (2.54 cm)
    private void calculate() {
        String hs = inputHeight.getText().toString().trim();
        if (hs.isEmpty()) { Toast.makeText(getContext(),"Enter height",Toast.LENGTH_SHORT).show(); return; }
        try {
            double heightCm = Double.parseDouble(hs);
            if (heightCm <= 0) { Toast.makeText(getContext(),"Height must be > 0",Toast.LENGTH_SHORT).show(); return; }
            int genderIdx = spinnerGender.getSelectedItemPosition(); // 0 male,1 female

            // convert to inches
            double inches = heightCm / 2.54;
            double baseInches = 60.0; // 5ft = 60 inches
            double idealKg;
            if (inches <= baseInches) {
                // if shorter than 5ft, scale down proportionally from base
                if (genderIdx == 0) idealKg = 50.0 * (inches / baseInches);
                else idealKg = 45.5 * (inches / baseInches);
            } else {
                double extra = inches - baseInches;
                double add = extra * 2.3; // 2.3 kg per inch
                if (genderIdx == 0) idealKg = 50.0 + add;
                else idealKg = 45.5 + add;
            }

            textIdealResult.setText(String.format("Ideal Weight: %.2f kg", idealKg));
            textIdealInfo.setText("Method: Devine approximation");
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (Exception e) { Toast.makeText(getContext(),"Invalid input",Toast.LENGTH_SHORT).show(); }
    }

    private void reset() {
        inputHeight.setText("");
        spinnerGender.setSelection(0);
        textIdealResult.setText("Ideal Weight: --");
        textIdealInfo.setText("");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }

    private void copy() {
        ClipboardManager cm = (ClipboardManager) getContext().getSystemService(getContext().CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("ideal", textIdealResult.getText().toString() + "\n" + textIdealInfo.getText().toString()));
        Toast.makeText(getContext(),"Copied",Toast.LENGTH_SHORT).show();
    }

    private void share() {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, textIdealResult.getText().toString() + "\n" + textIdealInfo.getText().toString());
        startActivity(Intent.createChooser(i,"Share via"));
    }
}
