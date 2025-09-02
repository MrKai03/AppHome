package com.example.myapplication.ui.khoacua;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
    private List<String> userList;
    private final OnDeleteClickListener listener;

    public interface OnDeleteClickListener {
        void onDeleteClick(String uid);
    }

    public UserAdapter(List<String> userList, OnDeleteClickListener listener) {
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String uid = userList.get(position);
        holder.textUid.setText(uid);
        holder.buttonDelete.setOnClickListener(v -> listener.onDeleteClick(uid));
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public void updateUserList(List<String> newUserList) {
        this.userList = newUserList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textUid;
        ImageButton buttonDelete;
        ViewHolder(View view) {
            super(view);
            textUid = view.findViewById(R.id.text_uid);
            buttonDelete = view.findViewById(R.id.button_delete_user);
        }
    }
}