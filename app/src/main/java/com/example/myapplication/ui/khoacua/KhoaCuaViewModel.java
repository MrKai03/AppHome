package com.example.myapplication.ui.khoacua;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import com.example.myapplication.mqtt.MqttClientManager;
import java.util.List;

public class KhoaCuaViewModel extends ViewModel {

    private final MqttClientManager mqttClientManager;

    public KhoaCuaViewModel() {
        mqttClientManager = MqttClientManager.getInstance();
    }

    public LiveData<Boolean> getLockStatus() {
        return mqttClientManager.getLockStatus();
    }

    public LiveData<String> getLockEventHistory() {
        return mqttClientManager.getLockEventHistory();
    }

    public LiveData<List<String>> getUserList() {
        return mqttClientManager.getUserList();
    }

    public void sendUnlockCommand() {
        mqttClientManager.sendUnlockCommand();
    }

    public void requestUserList() {

    }

    public void addUser(String uid) {
        mqttClientManager.addUser(uid);
    }

    public void deleteUser(String uid) {
        mqttClientManager.deleteUser(uid);
    }
}