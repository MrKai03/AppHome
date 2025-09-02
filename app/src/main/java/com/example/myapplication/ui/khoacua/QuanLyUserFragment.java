package com.example.myapplication.ui.khoacua;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;

public class QuanLyUserFragment extends Fragment {

    private MaterialToolbar toolbar;
    private TextInputEditText inputNewUid;
    private Button buttonAddUser;
    private RecyclerView recyclerViewUsers;
    private UserAdapter userAdapter;

    private KhoaCuaViewModel khoaCuaViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_quan_ly_user, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        khoaCuaViewModel = new ViewModelProvider(requireActivity()).get(KhoaCuaViewModel.class);

        initializeViews(view);
        setupRecyclerView();
        setupListeners();
        setupObservers();


        khoaCuaViewModel.requestUserList();
    }

    private void initializeViews(View view) {
        toolbar = view.findViewById(R.id.toolbar_manage_users);
        inputNewUid = view.findViewById(R.id.input_new_uid);
        buttonAddUser = view.findViewById(R.id.button_add_user);
        recyclerViewUsers = view.findViewById(R.id.recycler_view_users);
    }

    private void setupRecyclerView() {
        userAdapter = new UserAdapter(new ArrayList<>(), uid -> {

            new AlertDialog.Builder(getContext())
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc muốn xóa người dùng có UID: " + uid + "?")
                    .setPositiveButton("Xóa", (dialog, which) -> khoaCuaViewModel.deleteUser(uid))
                    .setNegativeButton("Hủy", null)
                    .show();
        });
        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewUsers.setAdapter(userAdapter);
    }

    private void setupListeners() {
        toolbar.setNavigationOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        buttonAddUser.setOnClickListener(v -> {
            String uid = inputNewUid.getText().toString().trim().toUpperCase();
            if (uid.isEmpty()) {
                Toast.makeText(getContext(), "Vui lòng nhập UID", Toast.LENGTH_SHORT).show();
                return;
            }
            khoaCuaViewModel.addUser(uid);
            inputNewUid.setText("");
            Toast.makeText(getContext(), "Đã gửi yêu cầu thêm người dùng", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupObservers() {

        khoaCuaViewModel.getUserList().observe(getViewLifecycleOwner(), users -> {
            userAdapter.updateUserList(users);
        });
    }
}
