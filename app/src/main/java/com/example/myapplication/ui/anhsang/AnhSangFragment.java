package com.example.myapplication.ui.anhsang;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.myapplication.R;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.materialswitch.MaterialSwitch;

public class AnhSangFragment extends Fragment {

    private AnhSangViewModel anhSangViewModel;
    private final LightControlViewHolder[] lightControls = new LightControlViewHolder[4];
    private Button buttonAllOn, buttonAllOff, buttonAllAuto;

    private static class LightControlViewHolder {
        ImageView lightIcon;
        TextView lightName;
        MaterialSwitch lightSwitch;
        MaterialButtonToggleGroup lightModeGroup;
        Button buttonManual;
        Button buttonAuto;

        LightControlViewHolder(View containerView) {
            lightIcon = containerView.findViewById(R.id.light_icon);
            lightName = containerView.findViewById(R.id.light_name);
            lightSwitch = containerView.findViewById(R.id.light_switch);
            lightModeGroup = containerView.findViewById(R.id.light_mode_toggle_group);
            buttonManual = containerView.findViewById(R.id.button_manual);
            buttonAuto = containerView.findViewById(R.id.button_auto);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_anh_sang, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        anhSangViewModel = new ViewModelProvider(this).get(AnhSangViewModel.class);

        initializeViews(view);
        setupInitialUI();
        setupListeners();
        setupObservers();
    }

    private void initializeViews(View view) {
        lightControls[0] = new LightControlViewHolder(view.findViewById(R.id.light1));
        lightControls[1] = new LightControlViewHolder(view.findViewById(R.id.light2));
        lightControls[2] = new LightControlViewHolder(view.findViewById(R.id.light3));
        lightControls[3] = new LightControlViewHolder(view.findViewById(R.id.light4));

        buttonAllOn = view.findViewById(R.id.button_all_on);
        buttonAllOff = view.findViewById(R.id.button_all_off);
        buttonAllAuto = view.findViewById(R.id.button_all_auto);
    }

    private void setupInitialUI() {
        for (int i = 0; i < lightControls.length; i++) {
            lightControls[i].lightName.setText("Đèn " + (i + 1));
        }
    }

    private void setupListeners() {
        for (int i = 0; i < lightControls.length; i++) {
            final int lightIndex = i;
            LightControlViewHolder holder = lightControls[i];

            holder.lightSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (buttonView.isPressed()) {
                    anhSangViewModel.sendLightCommand(lightIndex, isChecked);
                }
            });

            holder.lightModeGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
                if (isChecked) {
                    if (checkedId == R.id.button_auto) {
                        anhSangViewModel.sendLightModeCommand(lightIndex, "AUTO");
                    } else if (checkedId == R.id.button_manual) {
                        boolean currentState = holder.lightSwitch.isChecked();
                        anhSangViewModel.sendLightCommand(lightIndex, currentState);
                    }
                }
            });
        }

        buttonAllOn.setOnClickListener(v -> anhSangViewModel.sendAllLightsCommand(true));
        buttonAllOff.setOnClickListener(v -> anhSangViewModel.sendAllLightsCommand(false));
        buttonAllAuto.setOnClickListener(v -> anhSangViewModel.sendAllLightsModeCommand("AUTO"));
    }

    private void setupObservers() {
        for (int i = 0; i < lightControls.length; i++) {
            final int lightIndex = i;
            LightControlViewHolder holder = lightControls[i];

            anhSangViewModel.getLightStatus(lightIndex).observe(getViewLifecycleOwner(), isOn -> {
                holder.lightSwitch.setChecked(isOn);
                if (isOn) {
                    holder.lightIcon.setImageResource(R.drawable.ic_lightbulb); // Hình đèn sáng
                    holder.lightIcon.clearColorFilter();
                } else {
                    holder.lightIcon.setImageResource(R.drawable.ic_lightbulb_off); // Hình đèn tắt
                    holder.lightIcon.clearColorFilter(); // Xóa bộ lọc màu
                }
            });

            anhSangViewModel.getAutoModeStatus(lightIndex).observe(getViewLifecycleOwner(), isAuto -> {
                if (isAuto) {
                    holder.lightModeGroup.check(R.id.button_auto);
                } else {
                    holder.lightModeGroup.check(R.id.button_manual);
                }
            });
        }
    }
}
