package com.example.myapplication.ui.khoacua;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
    private final List<String> eventList;

    public HistoryAdapter(List<String> eventList) {
        this.eventList = eventList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lich_su, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String event = eventList.get(position);
        String[] parts = event.split("\n");
        holder.textEventDescription.setText(parts[0]);
        if (parts.length > 1) {
            holder.textEventTime.setText(parts[1]);
        }
    }

    @Override
    public int getItemCount() {
        return eventList.size();
    }

    public void addEvent(String newEvent) {
        eventList.add(0, newEvent);
        notifyItemInserted(0);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textEventDescription;
        TextView textEventTime;
        ViewHolder(View view) {
            super(view);
            textEventDescription = view.findViewById(R.id.text_event_description);
            textEventTime = view.findViewById(R.id.text_event_time);
        }
    }
}