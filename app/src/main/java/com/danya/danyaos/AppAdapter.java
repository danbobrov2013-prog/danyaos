package com.danya.danyaos;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AppAdapter extends RecyclerView.Adapter<AppAdapter.Holder> {
    public interface Listener {
        void onAppClick(AppEntry app);
        void onAppLongClick(AppEntry app);
    }

    private final LayoutInflater inflater;
    private final Listener listener;
    private final Context context;
    private final List<AppEntry> items = new ArrayList<>();

    public AppAdapter(Context context, Listener listener) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void submit(List<AppEntry> apps) {
        items.clear();
        if (apps != null) items.addAll(apps);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(inflater.inflate(R.layout.item_app, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        final AppEntry app = items.get(position);
        holder.icon.setImageDrawable(app.icon);

        int size = (int) (Prefs.iconSizeDp(context)
                * context.getResources().getDisplayMetrics().density + 0.5f);
        ViewGroup.LayoutParams iconParams = holder.icon.getLayoutParams();
        iconParams.width = size;
        iconParams.height = size;
        holder.icon.setLayoutParams(iconParams);

        int iconSize = Prefs.get(context).getInt(Prefs.ICON_SIZE, Prefs.ICON_MEDIUM);
        holder.label.setTextSize(iconSize == Prefs.ICON_SMALL ? 10
                : iconSize == Prefs.ICON_LARGE ? 12 : 11);
        holder.label.setText(app.label);
        holder.itemView.setOnClickListener(v -> listener.onAppClick(app));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onAppLongClick(app);
            return true;
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView label;

        Holder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.app_icon);
            label = itemView.findViewById(R.id.app_label);
        }
    }
}
