package com.example.projectcalculator;


import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.text.DecimalFormat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;

import com.example.projectcalculator.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private TextView display;
    CalculatorClickHandler click = new CalculatorClickHandler();
    Model model = new Model();
    private String currentInput = "0";
    private boolean newNumber = true;
    private double lastSecondNum = 0;
    private boolean equalsPressed = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);
        initLayout();
    }
    private void initLayout() {
        ConstraintSet set = new ConstraintSet();
        ConstraintLayout layout = binding.main;

        final int KEYS_WIDTH = 5;
        final int KEYS_HEIGHT = 4;

        int[][] horizontals = new int[KEYS_HEIGHT][KEYS_WIDTH];
        int[][] verticals = new int[KEYS_WIDTH][KEYS_HEIGHT];

        String[] text = getResources().getStringArray(R.array.btnText);
        String[] tag = getResources().getStringArray(R.array.btnTag);

        display = new TextView(this);
        display.setId(View.generateViewId());
        display.setText("0");
        display.setTextSize(48);
        display.setGravity(Gravity.END | Gravity.CLIP_VERTICAL);
        layout.addView(display);

        //Create Buttons
        int count = 0;
        for (int i = 0; i < KEYS_HEIGHT; i++) {
            for (int c = 0; c < KEYS_WIDTH; c++) {
                Button btn = new Button(this);
                btn.setId(View.generateViewId());
                btn.setBackgroundTintList(ColorStateList.valueOf(Color.GREEN));
                btn.setText(text[count]);
                btn.setTextSize(28);
                btn.setTag(tag[count]);

                btn.setOnClickListener(click);

                layout.addView(btn);

                horizontals[i][c] = btn.getId();
                verticals[c][i] = btn.getId();
                count++;
            }
        }
        set.clone(layout);

        //Button Constraints
        for (int i = 0; i < KEYS_HEIGHT; i++) {
            for (int c = 0; c < KEYS_WIDTH; c++) {
                int id = horizontals[i][c];
                set.constrainWidth(id, ConstraintSet.MATCH_CONSTRAINT);
                set.constrainHeight(id, ConstraintSet.MATCH_CONSTRAINT);
            }
        }
        //Display Constraints
        set.constrainWidth(display.getId(), ConstraintSet.MATCH_CONSTRAINT);
        set.connect(display.getId(), ConstraintSet.TOP, R.id.guideNorth, ConstraintSet.TOP, 32);
        set.connect(display.getId(), ConstraintSet.START, R.id.guideWest, ConstraintSet.START, 16);
        set.connect(display.getId(), ConstraintSet.END, R.id.guideEast, ConstraintSet.END, 16);

        //Chains
        for (int r = 0; r < KEYS_HEIGHT; r++) {
            set.createHorizontalChain(
                    R.id.guideWest, ConstraintSet.RIGHT,
                    R.id.guideEast, ConstraintSet.LEFT,
                    horizontals[r], null, ConstraintSet.CHAIN_SPREAD
            );
        }
        for (int c = 0; c < KEYS_WIDTH; c++) {
            set.createVerticalChain(
                    display.getId(), ConstraintSet.BOTTOM,
                    R.id.guideSouth, ConstraintSet.TOP,
                    verticals[c], null, ConstraintSet.CHAIN_SPREAD
            );
        }
        set.applyTo(layout);
    }

    //CONTROLLER HANDLES BUTTON INPUTS
    class CalculatorClickHandler implements View.OnClickListener {
        @Override
        public void onClick(View view) {
            String tag = view.getTag().toString();

            switch (tag) {
                case "btn0": case "btn1": case "btn2": case "btn3":
                case "btn4": case "btn5": case "btn6":
                case "btn7": case "btn8": case "btn9":
                    handleDigit(((Button)view).getText().toString());
                    break;

                case "btnDec": handleDigit("."); break;

                case "btnPlus": handleOperator("+"); break;
                case "btnSub": handleOperator("-"); break;
                case "btnMult": handleOperator("×"); break;
                case "btnDiv": handleOperator("÷"); break;
                case "btnSqrt": handleSqrt(); break;
                case "btnPerc": handlePercent(); break;
                case "btnNeg": handleNegate(); break;

                case "btnEq": handleEquals();break;
                case "btnClear": clearAll(); break;
            }
        }
    }
    //CONTROLLERS
    private void handleDigit(String digit) {
        if (newNumber) {
            if (digit.equals(".")) {
                currentInput = "0.";
            } else {
                currentInput = digit;
            }
            newNumber = false;
        } else {
            if (digit.equals(".") && currentInput.contains(".")) {
                return;
            }
            currentInput += digit;
        }

        display.setText(currentInput);
    }
    private void handleOperator(String op){
        if (!model.operator.isEmpty() && !newNumber) {
            model.secondNum = Double.parseDouble(currentInput);
            double result = model.calculate();

            currentInput = formatResult(result);
            display.setText(currentInput);
            model.firstNum = result;
        }
        else {
            model.firstNum = Double.parseDouble(currentInput);
        }
        model.operator = op;
        newNumber = true;
        equalsPressed = false;
    }
    private void handleSqrt() {
        double value = Double.parseDouble(currentInput);

        if (value >= 0) {
            double result = Math.sqrt(value);
            currentInput = formatResult(result);
            display.setText(currentInput);
        }
        newNumber = true;
    }
    private void handlePercent() {
        double value = Double.parseDouble(currentInput);

        if (model.operator == null || model.operator.isEmpty()) {
            value = 0;
        }
        else if (model.operator.equals("+") || model.operator.equals("-")) {
            value = model.firstNum * (value / 100.0);
        }
        else if (model.operator.equals("×") || model.operator.equals("÷")) {
            value = value / 100.0;
        }
        currentInput = formatResult(value);
        display.setText(currentInput);
    }
    private void handleNegate() {

        double value = Double.parseDouble(currentInput);
        value = -value;
        currentInput = formatResult(value);
        display.setText(currentInput);
    }
    private void handleEquals(){

        if (model.operator == null || model.operator.isEmpty()) {
            display.setText(currentInput);
            newNumber = true;
            return;
        }

        if (!equalsPressed) {
            model.secondNum = Double.parseDouble(currentInput);
            lastSecondNum = model.secondNum;
            equalsPressed = true;
        }
        else {
            model.secondNum = lastSecondNum;
        }

        double result = model.calculate();

        model.firstNum = result;
        currentInput = formatResult(result);
        display.setText(currentInput);

        newNumber = true;
    }
    private void clearAll(){
        currentInput = "0";
        display.setText("0");
        model.reset();
        newNumber = true;
    }

    //MODEL
    public class Model {

        double firstNum;
        double secondNum;
        String operator = "";

        public double calculate() {
            switch(operator) {
                case "+": return firstNum + secondNum;
                case "-": return firstNum - secondNum;
                case "×": return firstNum * secondNum;
                case "÷": if(secondNum == 0) return 0; return firstNum / secondNum;
            }
            return 0;
        }
        public void reset() {
            firstNum = 0;
            secondNum = 0;
            operator = "";
        }
    }
    private String formatResult(double value) {
        DecimalFormat df = new DecimalFormat("0.##########");
        return df.format(value);
    }

}
