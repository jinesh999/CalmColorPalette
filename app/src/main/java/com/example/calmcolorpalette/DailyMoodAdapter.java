package com.example.calmcolorpalette;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import android.content.Context; // ⭐️ NEW IMPORT

public class DailyMoodAdapter extends RecyclerView.Adapter<DailyMoodAdapter.MoodViewHolder> {

    private List<MoodEntry> dailyMoods;
    private final Context context; // ⭐️ NEW: Store context for localization

    public DailyMoodAdapter(Context context, List<MoodEntry> dailyMoods) {
        this.context = context; // ⭐️ Initialize context
        this.dailyMoods = dailyMoods;
    }

    public void updateList(List<MoodEntry> newList) {
        this.dailyMoods = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_daily_mood, parent, false);
        return new MoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MoodViewHolder holder, int position) {
        MoodEntry currentEntry = dailyMoods.get(position);

        // 1. Set Mood Text (Localized)
        // ⭐️ FIX: Use LocalizationHelper to translate the mood name
        String localizedMood = LocalizationHelper.getLocalizedMoodName(context, currentEntry.getMood());
        holder.tvMoodName.setText(localizedMood);

        // 2. Set Color Indicator
        try {
            holder.colorIndicator.getBackground().setColorFilter(
                    Color.parseColor(currentEntry.getColorCode()),
                    android.graphics.PorterDuff.Mode.SRC_IN);
        } catch (Exception e) {
            // Fallback for invalid hex code
            holder.colorIndicator.getBackground().setColorFilter(
                    Color.GRAY,
                    android.graphics.PorterDuff.Mode.SRC_IN);
        }

        // 3. Set Time Text (Localized and formatted by Locale.getDefault())
        long timestamp = currentEntry.getTimestamp();
        // Format the time (e.g., 10:30 AM) using the user's locale
        SimpleDateFormat timeFormat = new SimpleDateFormat("h:mm a", Locale.getDefault());
        String formattedTime = timeFormat.format(new Date(timestamp));

        // ⭐️ IMPROVEMENT: Localize the "Entered at" prefix if available in strings.xml,
        // otherwise, use a simple concatenation. Assuming no string resource for "Entered at" for now.
        holder.tvEntryTime.setText(context.getString(R.string.mood_entry_time_prefix) + " " + formattedTime);
        // NOTE: You must add <string name="mood_entry_time_prefix">Entered at</string> to your strings.xml
    }

    @Override
    public int getItemCount() {
        return dailyMoods.size();
    }

    public static class MoodViewHolder extends RecyclerView.ViewHolder {
        public TextView tvMoodName;
        public TextView tvEntryTime;
        public View colorIndicator;

        public MoodViewHolder(View itemView) {
            super(itemView);
            tvMoodName = itemView.findViewById(R.id.tvMoodName);
            tvEntryTime = itemView.findViewById(R.id.tvEntryTime);
            colorIndicator = itemView.findViewById(R.id.colorIndicator);
        }
    }
}