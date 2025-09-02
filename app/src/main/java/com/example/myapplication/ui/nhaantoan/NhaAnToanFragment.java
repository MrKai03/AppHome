package com.example.myapplication.ui.nhaantoan;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.R;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.materialswitch.MaterialSwitch;

public class NhaAnToanFragment extends Fragment {

    private TextView textStatusBanner;
    private MaterialCardView cardStatusBanner;
    private TextView textTempValue;
    private TextView textHumidValue;
    private TextView textGasValue;
    private ProgressBar progressGas;
    private MaterialSwitch switchFan;
    private MaterialSwitch switchPump;


    private NhaAnToanViewModel nhaAnToanViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_nha_an_toan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        nhaAnToanViewModel = new ViewModelProvider(this).get(NhaAnToanViewModel.class);

        initializeViews(view);
        setupObservers();
        setupListeners();
    }

    private void initializeViews(View view) {
        textStatusBanner = view.findViewById(R.id.text_status_banner);
        cardStatusBanner = view.findViewById(R.id.card_status_banner);
        textTempValue = view.findViewById(R.id.text_temp_value);
        textHumidValue = view.findViewById(R.id.text_humid_value);
        textGasValue = view.findViewById(R.id.text_gas_value);
        progressGas = view.findViewById(R.id.progress_gas);
        switchFan = view.findViewById(R.id.switch_fan);
        switchPump = view.findViewById(R.id.switch_pump);
    }

    private void setupObservers() {

        nhaAnToanViewModel.getTemperature().observe(getViewLifecycleOwner(), temp -> {
            textTempValue.setText(String.format("%.1f °C", temp));
        });


        nhaAnToanViewModel.getHumidity().observe(getViewLifecycleOwner(), humid -> {
            textHumidValue.setText(String.format("%.1f %%", humid));
        });


        nhaAnToanViewModel.getGasValue().observe(getViewLifecycleOwner(), gas -> {
            textGasValue.setText(String.valueOf(gas));
            progressGas.setProgress(gas);
        });


        nhaAnToanViewModel.getFanStatus().observe(getViewLifecycleOwner(), isOn -> {
            switchFan.setChecked(isOn);
        });


        nhaAnToanViewModel.getPumpStatus().observe(getViewLifecycleOwner(), isOn -> {
            switchPump.setChecked(isOn);
        });
    }

    private void setupListeners() {

        switchFan.setOnCheckedChangeListener((buttonView, isChecked) -> {
            nhaAnToanViewModel.sendFanCommand(isChecked);
        });


        switchPump.setOnCheckedChangeListener((buttonView, isChecked) -> {
            nhaAnToanViewModel.sendPumpCommand(isChecked);
        });
    }
}