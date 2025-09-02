package com.example.myapplication.ui.caidat;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.myapplication.mqtt.MqttClientManager;

public class CaiDatViewModel extends AndroidViewModel {

    private final MqttClientManager mqttClientManager;

    public CaiDatViewModel(Application application) {
        super(application);
        mqttClientManager = MqttClientManager.getInstance();
    }

    public LiveData<MqttClientManager.ConnectionStatus> getConnectionStatus() {
        return mqttClientManager.getConnectionStatus();
    }

    public void connectToMqtt(String broker, String port) {
        String serverUri = "tcp://" + broker + ":" + port;
        String clientId = "AndroidApp_" + System.currentTimeMillis();
        mqttClientManager.connect(getApplication(), serverUri, clientId);
    }
}
