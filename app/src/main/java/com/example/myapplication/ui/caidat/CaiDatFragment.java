package com.example.myapplication.ui.caidat;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.myapplication.R;
import com.google.android.material.textfield.TextInputEditText;

public class CaiDatFragment extends Fragment {


    private TextInputEditText inputMqttBroker;
    private TextInputEditText inputMqttPort;
    private Button buttonConnect;
    private TextView textConnectionStatus;
    private RadioGroup themeRadioGroup;



    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cai_dat, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);



        initializeViews(view);
        setupListeners();

    }

    private void initializeViews(View view) {
        inputMqttBroker = view.findViewById(R.id.input_mqtt_broker);
        inputMqttPort = view.findViewById(R.id.input_mqtt_port);
        buttonConnect = view.findViewById(R.id.button_connect);
        textConnectionStatus = view.findViewById(R.id.text_connection_status);
        themeRadioGroup = view.findViewById(R.id.theme_radio_group);
    }

    private void setupListeners() {

        buttonConnect.setOnClickListener(v -> {
            String broker = inputMqttBroker.getText().toString();
            String port = inputMqttPort.getText().toString();


            Toast.makeText(getContext(), "Đang kết nối đến " + broker, Toast.LENGTH_SHORT).show();
        });


        themeRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radio_light) {

                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            } else if (checkedId == R.id.radio_dark) {

                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else if (checkedId == R.id.radio_system) {

                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            }
        });
    }
}
