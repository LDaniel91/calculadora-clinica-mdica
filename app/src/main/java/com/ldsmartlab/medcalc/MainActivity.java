package com.ldsmartlab.medcalc;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import java.text.DecimalFormat;

public class MainActivity extends Activity {

    private EditText etAge, etWeight, etHeight, etCreatinine;
    private RadioGroup rgSex;
    private RadioButton rbMale, rbFemale;
    private TextView tvResults;
    private Button btnCalculate, btnClear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etAge = findViewById(R.id.etAge);
        etWeight = findViewById(R.id.etWeight);
        etHeight = findViewById(R.id.etHeight);
        etCreatinine = findViewById(R.id.etCreatinine);
        rgSex = findViewById(R.id.rgSex);
        rbMale = findViewById(R.id.rbMale);
        rbFemale = findViewById(R.id.rbFemale);
        tvResults = findViewById(R.id.tvResults);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnClear = findViewById(R.id.btnClear);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateAll();
            }
        });

        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearAll();
            }
        });
    }

    private void calculateAll() {
        String ageStr = etAge.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();
        String heightStr = etHeight.getText().toString().trim();
        String creatinineStr = etCreatinine.getText().toString().trim();

        if (ageStr.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty()) {
            Toast.makeText(this, "Complete edad, peso y altura", Toast.LENGTH_SHORT).show();
            return;
        }

        double age, weight, height;
        try {
            age = Double.parseDouble(ageStr);
            weight = Double.parseDouble(weightStr);
            height = Double.parseDouble(heightStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Valores numéricos inválidos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (age <= 0 || weight <= 0 || height <= 0) {
            Toast.makeText(this, "Los valores deben ser mayores a cero", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isMale = rbMale.isChecked();
        boolean isFemale = rbFemale.isChecked();
        if (!isMale && !isFemale) {
            Toast.makeText(this, "Seleccione el sexo", Toast.LENGTH_SHORT).show();
            return;
        }

        DecimalFormat df = new DecimalFormat("#.00");

        double heightM = height / 100.0;
        double imc = weight / (heightM * heightM);
        String imcClass = classifyIMC(imc);

        double mosteller = Math.sqrt((height * weight) / 3600.0);

        double inches = height / 2.54;
        double devine;
        if (isMale) {
            devine = 50.0 + 2.3 * (inches - 60.0);
        } else {
            devine = 45.5 + 2.3 * (inches - 60.0);
        }

        double fcMax = 220.0 - age;

        String crclLine;
        if (!creatinineStr.isEmpty()) {
            double creatinine;
            try {
                creatinine = Double.parseDouble(creatinineStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Creatinina inválida", Toast.LENGTH_SHORT).show();
                return;
            }
            if (creatinine <= 0) {
                Toast.makeText(this, "La creatinina debe ser mayor a cero", Toast.LENGTH_SHORT).show();
                return;
            }
            double crcl = ((140.0 - age) * weight) / (72.0 * creatinine);
            if (!isMale) {
                crcl *= 0.85;
            }
            String interpretation = interpretCrCl(crcl);
            crclLine = "5. Aclaramiento de creatinina (Cockcroft-Gault): " + df.format(crcl) + " mL/min (" + interpretation + ")";
        } else {
            crclLine = "5. Aclaramiento de creatinina: no calculado";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("1. IMC: ").append(df.format(imc)).append(" kg/m² (").append(imcClass).append(")\n");
        sb.append("2. Superficie Corporal (Mosteller): ").append(df.format(mosteller)).append(" m²\n");
        sb.append("3. Peso Ideal (Devine): ").append(df.format(devine)).append(" kg\n");
        sb.append("4. FC Máxima: ").append(df.format(fcMax)).append(" lpm\n");
        sb.append(crclLine);

        tvResults.setText(sb.toString());
    }

    private String classifyIMC(double imc) {
        if (imc < 18.5) {
            return "Bajo peso";
        } else if (imc < 25.0) {
            return "Normal";
        } else if (imc < 30.0) {
            return "Sobrepeso";
        } else {
            return "Obesidad";
        }
    }

    private String interpretCrCl(double crcl) {
        if (crcl >= 90.0) {
            return "Normal";
        } else if (crcl >= 60.0) {
            return "Leve";
        } else if (crcl >= 30.0) {
            return "Moderado";
        } else if (crcl >= 15.0) {
            return "Severo";
        } else {
            return "Fallo renal";
        }
    }

    private void clearAll() {
        etAge.setText("");
        etWeight.setText("");
        etHeight.setText("");
        etCreatinine.setText("");
        rgSex.clearCheck();
        tvResults.setText("");
    }
}
