package com.example.myapplication.ui.anhsang;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import com.example.myapplication.mqtt.MqttClientManager;

public class AnhSangViewModel extends ViewModel {

    private final MqttClientManager mqttClientManager;

    public AnhSangViewModel() {
        mqttClientManager = MqttClientManager.getInstance();
    }

    public LiveData<Boolean> getLightStatus(int lightIndex) {
        return mqttClientManager.getLightStatus(lightIndex);
    }

    public LiveData<Boolean> getAutoModeStatus(int lightIndex) {
        return mqttClientManager.getLightAutoMode(lightIndex);
    }

    public void sendLightCommand(int lightIndex, boolean isOn) {
        mqttClientManager.sendLightCommand(lightIndex, isOn);
    }

    public void sendLightModeCommand(int lightIndex, String mode) {
        mqttClientManager.sendLightModeCommand(lightIndex, mode);
    }

    public void sendAllLightsCommand(boolean isOn) {
        mqttClientManager.sendAllLightsCommand(isOn);
    }

    public void sendAllLightsModeCommand(String mode) {
        mqttClientManager.sendAllLightsModeCommand(mode);
    }
}