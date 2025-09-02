package com.example.myapplication.mqtt;

import android.content.Context;
import android.util.Log;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import org.eclipse.paho.android.service.MqttAndroidClient;
import org.eclipse.paho.client.mqttv3.IMqttActionListener;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.IMqttToken;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;

import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MqttClientManager {

    private static final String TAG = "MqttClientManager";
    private static MqttClientManager instance;
    private MqttAndroidClient mqttAndroidClient;
    private static final int NUM_LIGHTS = 4;
    private final Gson gson = new Gson();

    public enum ConnectionStatus { CONNECTING, CONNECTED, DISCONNECTED, ERROR }

    private final MutableLiveData<ConnectionStatus> connectionStatus = new MutableLiveData<>(ConnectionStatus.DISCONNECTED);
    private final MutableLiveData<Float> temperature = new MutableLiveData<>(0.0f);
    private final MutableLiveData<Float> humidity = new MutableLiveData<>(0.0f);
    private final MutableLiveData<Integer> gasValue = new MutableLiveData<>(0);
    private final MutableLiveData<Boolean> isFanOn = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isPumpOn = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean>[] lightStatus = new MutableLiveData[NUM_LIGHTS];
    private final MutableLiveData<Boolean>[] lightAutoMode = new MutableLiveData[NUM_LIGHTS];
    private final MutableLiveData<Boolean> isLocked = new MutableLiveData<>(true);
    private final MutableLiveData<String> lockEventHistory = new MutableLiveData<>();
    private final MutableLiveData<List<String>> userList = new MutableLiveData<>(new ArrayList<>());

    private MqttClientManager() {
        for (int i = 0; i < NUM_LIGHTS; i++) {
            lightStatus[i] = new MutableLiveData<>(false);
            lightAutoMode[i] = new MutableLiveData<>(true);
        }
    }

    public static synchronized MqttClientManager getInstance() {
        if (instance == null) {
            instance = new MqttClientManager();
        }
        return instance;
    }

    public LiveData<ConnectionStatus> getConnectionStatus() { return connectionStatus; }
    public LiveData<Float> getTemperature() { return temperature; }
    public LiveData<Float> getHumidity() { return humidity; }
    public LiveData<Integer> getGasValue() { return gasValue; }
    public LiveData<Boolean> getFanStatus() { return isFanOn; }
    public LiveData<Boolean> getPumpStatus() { return isPumpOn; }
    public LiveData<Boolean> getLightStatus(int index) { return lightStatus[index]; }
    public LiveData<Boolean> getLightAutoMode(int index) { return lightAutoMode[index]; }
    public LiveData<Boolean> getLockStatus() { return isLocked; }
    public LiveData<String> getLockEventHistory() { return lockEventHistory; }
    public LiveData<List<String>> getUserList() { return userList; }


    public void connect(Context context, String serverUri, String clientId) {
        if (mqttAndroidClient != null && mqttAndroidClient.isConnected()) {
            Log.d(TAG, "Already connected");
            return;
        }

        connectionStatus.postValue(ConnectionStatus.CONNECTING);
        mqttAndroidClient = new MqttAndroidClient(context.getApplicationContext(), serverUri, clientId);
        mqttAndroidClient.setCallback(new MqttCallbackExtended() {
            @Override
            public void connectComplete(boolean reconnect, String serverURI) {
                Log.d(TAG, (reconnect ? "Reconnected" : "Connected") + " to: " + serverURI);
                connectionStatus.postValue(ConnectionStatus.CONNECTED);
                subscribeToAllTopics();
            }

            @Override
            public void connectionLost(Throwable cause) {
                Log.d(TAG, "Connection lost!");
                connectionStatus.postValue(ConnectionStatus.DISCONNECTED);
            }

            @Override
            public void messageArrived(String topic, MqttMessage message) {
                handleIncomingMessage(topic, message);
            }

            @Override
            public void deliveryComplete(IMqttDeliveryToken token) {
                // Not used in this app
            }
        });

        MqttConnectOptions mqttConnectOptions = new MqttConnectOptions();
        mqttConnectOptions.setAutomaticReconnect(true);
        mqttConnectOptions.setCleanSession(false);

        try {
            mqttAndroidClient.connect(mqttConnectOptions, null, new IMqttActionListener() {
                @Override
                public void onSuccess(IMqttToken asyncActionToken) {
                    // connectComplete will be called
                }

                @Override
                public void onFailure(IMqttToken asyncActionToken, Throwable exception) {
                    Log.e(TAG, "Failed to connect to: " + serverUri, exception);
                    connectionStatus.postValue(ConnectionStatus.ERROR);
                }
            });
        } catch (MqttException ex) {
            Log.e(TAG, "Exception while connecting", ex);
            connectionStatus.postValue(ConnectionStatus.ERROR);
        }
    }

    private void subscribeToAllTopics() {
        subscribeToTopic("do_an_tot_nghiep/sensors/#");
        subscribeToTopic("do_an_tot_nghiep/status/#");
        subscribeToTopic("smartlock/events");
        subscribeToTopic("smartlock/users/list");
    }

    private void subscribeToTopic(String topic) {
        try {
            if (mqttAndroidClient != null && mqttAndroidClient.isConnected()) {
                mqttAndroidClient.subscribe(topic, 0);
            }
        } catch (MqttException e) {
            Log.e(TAG, "Exception while subscribing to " + topic, e);
        }
    }

    private void publishMessage(String topic, String payload) {
        try {
            if (mqttAndroidClient != null && mqttAndroidClient.isConnected()) {
                MqttMessage message = new MqttMessage(payload.getBytes());
                mqttAndroidClient.publish(topic, message);
            }
        } catch (MqttException e) {
            Log.e(TAG, "Exception while publishing to " + topic, e);
        }
    }

    private void handleIncomingMessage(String topic, MqttMessage message) {
        String payload = new String(message.getPayload());
        Log.d(TAG, "Message Arrived: " + topic + " - " + payload);

        try {
            if (topic.startsWith("do_an_tot_nghiep/")) {
                handleSmartHomeMessage(topic, payload);
            } else if (topic.startsWith("smartlock/")) {
                handleSmartLockMessage(topic, payload);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to parse payload: " + payload, e);
        }
    }

    private void handleSmartHomeMessage(String topic, String payload) {
        if (topic.equals("do_an_tot_nghiep/sensors/temperature")) {
            temperature.postValue(Float.parseFloat(payload));
        } else if (topic.equals("do_an_tot_nghiep/sensors/humidity")) {
            humidity.postValue(Float.parseFloat(payload));
        } else if (topic.equals("do_an_tot_nghiep/sensors/gas")) {
            gasValue.postValue(Integer.parseInt(payload));
        } else if (topic.equals("do_an_tot_nghiep/status/fan")) {
            isFanOn.postValue(payload.equalsIgnoreCase("ON"));
        } else if (topic.equals("do_an_tot_nghiep/status/pump")) {
            isPumpOn.postValue(payload.equalsIgnoreCase("ON"));
        } else if (topic.startsWith("do_an_tot_nghiep/status/light")) {
            int lightIndex = Integer.parseInt(topic.substring(topic.length() - 1)) - 1;
            if (lightIndex >= 0 && lightIndex < NUM_LIGHTS) {
                lightStatus[lightIndex].postValue(payload.equalsIgnoreCase("ON"));
            }
        }
    }

    private void handleSmartLockMessage(String topic, String payload) {
        if (topic.equals("smartlock/events")) {
            JsonObject eventJson = JsonParser.parseString(payload).getAsJsonObject();
            String status = eventJson.get("status").getAsString();

            String timeStamp = new SimpleDateFormat("HH:mm, dd/MM/yyyy", Locale.getDefault()).format(new Date());
            String historyMessage;

            if ("granted".equals(status)) {
                isLocked.postValue(false);
                String uid = eventJson.has("uid") ? eventJson.get("uid").getAsString() : "Keypad";
                historyMessage = "✅ Mở khóa thành công - " + uid + "\n" + timeStamp;
                new android.os.Handler().postDelayed(() -> isLocked.postValue(true), 5000);

            } else {
                historyMessage = "❌ Truy cập bị từ chối\n" + timeStamp;
            }
            lockEventHistory.postValue(historyMessage);

        } else if (topic.equals("smartlock/users/list")) {
            Type listType = new TypeToken<ArrayList<String>>() {}.getType();
            List<String> users = gson.fromJson(payload, listType);
            userList.postValue(users);
        }
    }


    public void sendFanCommand(boolean turnOn) {
        publishMessage("do_an_tot_nghiep/commands/fan", turnOn ? "ON" : "OFF");
    }
    public void sendPumpCommand(boolean turnOn) {
        publishMessage("do_an_tot_nghiep/commands/pump", turnOn ? "ON" : "OFF");
    }

    // Lệnh cho Đèn (đã có logic cập nhật lạc quan)
    public void sendLightCommand(int lightIndex, boolean isOn) {
        if (lightIndex < 0 || lightIndex >= NUM_LIGHTS) return;
        String payload = isOn ? "ON" : "OFF";
        String topic = "do_an_tot_nghiep/commands/light" + (lightIndex + 1);
        publishMessage(topic, payload);

        // Cập nhật giao diện ngay lập tức
        if (lightStatus[lightIndex].getValue() == null || lightStatus[lightIndex].getValue() != isOn) {
            lightStatus[lightIndex].postValue(isOn);
        }
        // Khi bật/tắt thủ công, luôn chuyển về chế độ Thủ công
        if (lightAutoMode[lightIndex].getValue() == null || lightAutoMode[lightIndex].getValue()) {
            lightAutoMode[lightIndex].postValue(false);
        }
    }

    public void sendLightModeCommand(int lightIndex, String mode) {
        if (lightIndex < 0 || lightIndex >= NUM_LIGHTS) return;
        String topic = "do_an_tot_nghiep/commands/light" + (lightIndex + 1);
        publishMessage(topic, mode);

        // Cập nhật giao diện ngay lập tức
        boolean isAuto = "AUTO".equalsIgnoreCase(mode);
        if (lightAutoMode[lightIndex].getValue() == null || lightAutoMode[lightIndex].getValue() != isAuto) {
            lightAutoMode[lightIndex].postValue(isAuto);
        }
    }

    // Lệnh chung cho Đèn
    public void sendAllLightsCommand(boolean isOn) {
        for (int i = 0; i < NUM_LIGHTS; i++) {
            sendLightCommand(i, isOn);
        }
    }
    public void sendAllLightsModeCommand(String mode) {
        for (int i = 0; i < NUM_LIGHTS; i++) {
            sendLightModeCommand(i, mode);
        }
    }

    public void sendUnlockCommand() {
        publishMessage("smartlock/commands/unlock", "OPEN");
    }
    public void requestUserList() {
        publishMessage("smartlock/users/get", "");
    }
    public void addUser(String uid) {
        JsonObject json = new JsonObject();
        json.addProperty("action", "add");
        json.addProperty("uid", uid);
        publishMessage("smartlock/users/manage", gson.toJson(json));
    }
    public void deleteUser(String uid) {
        JsonObject json = new JsonObject();
        json.addProperty("action", "delete");
        json.addProperty("uid", uid);
        publishMessage("smartlock/users/manage", gson.toJson(json));
    }
}