package com.example.myapplication.ui.nhaantoan;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import com.example.myapplication.mqtt.MqttClientManager;

public class NhaAnToanViewModel extends ViewModel {

    private final MqttClientManager mqttClientManager;

    public NhaAnToanViewModel() {
        mqttClientManager = MqttClientManager.getInstance();
    }

    public LiveData<Float> getTemperature() {
        return mqttClientManager.getTemperature();
    }

    public LiveData<Float> getHumidity() {
        return mqttClientManager.getHumidity();
    }

    public LiveData<Integer> getGasValue() {
        return mqttClientManager.getGasValue();
    }

    public LiveData<Boolean> getFanStatus() {
        return mqttClientManager.getFanStatus();
    }

    public LiveData<Boolean> getPumpStatus() {
        return mqttClientManager.getPumpStatus();
    }
    public void sendFanCommand(boolean turnOn) {
        mqttClientManager.sendFanCommand(turnOn);
    }

    public void sendPumpCommand(boolean turnOn) {
        mqttClientManager.sendPumpCommand(turnOn);
    }
}