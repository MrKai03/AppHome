package com.example.myapplication.ui.khoacua;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;

import java.util.ArrayList;

public class KhoaCuaFragment extends Fragment {

    private ImageView imageLockStatus;
    private TextView textLockStatus;
    private Button buttonUnlockRemote;
    private Button buttonManageUsers;
    private RecyclerView recyclerViewHistory;
    private HistoryAdapter historyAdapter;

    private KhoaCuaViewModel khoaCuaViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_khoa_cua, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        khoaCuaViewModel = new ViewModelProvider(requireActivity()).get(KhoaCuaViewModel.class);

        initializeViews(view);
        setupRecyclerView();
        setupListeners();
        setupObservers();
    }

    private void initializeViews(View view) {
        imageLockStatus = view.findViewById(R.id.image_lock_status);
        textLockStatus = view.findViewById(R.id.text_lock_status);
        buttonUnlockRemote = view.findViewById(R.id.button_unlock_remote);
        buttonManageUsers = view.findViewById(R.id.button_manage_users);
        recyclerViewHistory = view.findViewById(R.id.recycler_view_history);
    }

    private void setupRecyclerView() {
        historyAdapter = new HistoryAdapter(new ArrayList<>());
        recyclerViewHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewHistory.setAdapter(historyAdapter);
    }

    private void setupListeners() {
        buttonManageUsers.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.quanLyUserFragment);
        });

        buttonUnlockRemote.setOnClickListener(v -> {
            khoaCuaViewModel.sendUnlockCommand();
            Toast.makeText(getContext(), "Đã gửi yêu cầu mở khóa", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupObservers() {
        khoaCuaViewModel.getLockStatus().observe(getViewLifecycleOwner(), isLocked -> {
            if (isLocked) {
                imageLockStatus.setImageResource(R.drawable.ic_lock_closed);
                int lockedColor = ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark);

                textLockStatus.setText("ĐANG KHÓA");
                textLockStatus.setTextColor(lockedColor);
            } else {
                imageLockStatus.setImageResource(R.drawable.ic_lock_open);
                int unlockedColor = ContextCompat.getColor(requireContext(), android.R.color.holo_green_dark);

                textLockStatus.setText("ĐÃ MỞ");
                textLockStatus.setTextColor(unlockedColor);
            }
        });

        khoaCuaViewModel.getLockEventHistory().observe(getViewLifecycleOwner(), newEvent -> {
            if (newEvent != null && !newEvent.isEmpty()) {
                historyAdapter.addEvent(newEvent);
                recyclerViewHistory.scrollToPosition(0);
            }
        });
    }
}
