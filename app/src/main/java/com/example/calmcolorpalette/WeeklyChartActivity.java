package com.example.calmcolorpalette;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.net.Uri;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class WeeklyChartActivity extends BaseActivity {

    PieChart pieChart;
    RecyclerView rvMoodReport;
    ImageButton btnShareReport;
    MoodDatabase db;

    private List<MoodReportItem> currentReportItems = new ArrayList<>();

    // Definition for the data model used in the report list
    public static class MoodReportItem {
        public final String moodKey;
        public final int count;
        public final String colorCode;

        public MoodReportItem(String moodKey, int count, String colorCode) {
            this.moodKey = moodKey;
            this.count = count;
            this.colorCode = colorCode;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weekly_chart);

        pieChart = findViewById(R.id.pieChart);
        rvMoodReport = findViewById(R.id.rvMoodReport);
        btnShareReport = findViewById(R.id.btnShareReport);
        db = MoodDatabase.getInstance(this);

        setupPieChart();
        loadChartData();

        btnShareReport.setOnClickListener(v -> shareReportPdf());
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setExtraOffsets(5, 10, 5, 5);
        pieChart.setDragDecelerationFrictionCoef(0.95f);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setTransparentCircleRadius(61f);
        pieChart.getLegend().setWordWrapEnabled(true);
        pieChart.setCenterText(getString(R.string.chart_center_text));
    }

    private String getLocalizedMoodName(String moodKey) {
        int resId = getStringResIdForMood(moodKey);
        if (resId != 0) {
            return getString(resId);
        }
        return moodKey;
    }

    private int getStringResIdForMood(String moodKey) {
        try {
            String resName = "mood_" + moodKey.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "");
            return getResources().getIdentifier(resName, "string", getPackageName());
        } catch (Exception e) {
            return 0;
        }
    }

    private void loadChartData() {
        long sevenDaysAgoMillis = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7);
        String sevenDaysAgo = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date(sevenDaysAgoMillis));

        List<MoodEntry> moods = db.moodDao().getLastSevenDaysMoods(sevenDaysAgo);

        if (moods.isEmpty()) {
            pieChart.setCenterText(getString(R.string.no_mood_data_chart));
            pieChart.invalidate();
            rvMoodReport.setAdapter(new MoodReportAdapter(Collections.emptyList()));
            btnShareReport.setVisibility(View.GONE);
            currentReportItems = Collections.emptyList();
            return;
        }

        Map<String, Integer> moodCount = new HashMap<>();
        Map<String, String> moodColorMap = new HashMap<>();
        List<MoodReportItem> reportItems = new ArrayList<>();

        for (MoodEntry mood : moods) {
            moodCount.put(mood.getMood(), moodCount.getOrDefault(mood.getMood(), 0) + 1);
            moodColorMap.put(mood.getMood(), mood.getColorCode());
        }

        ArrayList<PieEntry> entries = new ArrayList<>();
        ArrayList<Integer> colors = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : moodCount.entrySet()) {
            String moodKey = entry.getKey();

            entries.add(new PieEntry(entry.getValue(), getLocalizedMoodName(moodKey)));
            String colorCode = moodColorMap.get(moodKey);

            try {
                colors.add(Color.parseColor(colorCode));
            } catch (IllegalArgumentException e) {
                colors.add(Color.GRAY);
            }

            reportItems.add(new MoodReportItem(moodKey, entry.getValue(), colorCode));
        }

        PieDataSet dataSet = new PieDataSet(entries, getString(R.string.weekly_mood_distribution_title));
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);
        dataSet.setColors(colors);
        PieData data = new PieData(dataSet);
        data.setValueTextSize(16f);
        data.setValueTextColor(Color.BLACK);
        pieChart.setData(data);
        pieChart.animateY(1400);
        pieChart.setCenterText(getString(R.string.chart_center_text));
        pieChart.invalidate();

        reportItems.sort((a, b) -> Integer.compare(b.count, a.count));
        currentReportItems = reportItems;

        rvMoodReport.setLayoutManager(new LinearLayoutManager(this));
        rvMoodReport.setAdapter(new MoodReportAdapter(currentReportItems));
        btnShareReport.setVisibility(View.VISIBLE);
    }

    private void shareReportPdf() {
        List<MoodEntry> moods = db.moodDao().getAllMoods();

        if (moods.isEmpty()) {
            Toast.makeText(this, getString(R.string.no_data_to_share_toast), Toast.LENGTH_SHORT).show();
            return;
        }

        // Requires PdfGenerator class
        File pdfFile = PdfGenerator.generatePdfReport(this, moods);

        if (pdfFile != null) {
            // Requires SharePdfHelper class
            SharePdfHelper.shareFile(this, pdfFile, "", getString(R.string.report_share_subject));

        } else {
            Toast.makeText(this, getString(R.string.pdf_error_saving), Toast.LENGTH_LONG).show();
        }
    }

    // --- RecyclerView Adapter ---
    private class MoodReportAdapter extends RecyclerView.Adapter<MoodReportAdapter.ReportViewHolder> {

        private final List<MoodReportItem> reportItems;

        public MoodReportAdapter(List<MoodReportItem> reportItems) {
            this.reportItems = reportItems;
        }

        @NonNull
        @Override
        public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            // ⭐️ This line needs the item_mood_report.xml file to exist.
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mood_report, parent, false);
            return new ReportViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
            MoodReportItem item = reportItems.get(position);

            String localizedMoodName = getLocalizedMoodName(item.moodKey);

            holder.tvMoodName.setText(localizedMoodName);
            holder.tvCount.setText(String.valueOf(item.count));

            try {
                holder.moodColorIndicator.setBackgroundColor(Color.parseColor(item.colorCode));
            } catch (IllegalArgumentException e) {
                holder.moodColorIndicator.setBackgroundColor(Color.GRAY);
            }
        }

        @Override
        public int getItemCount() {
            return reportItems.size();
        }

        class ReportViewHolder extends RecyclerView.ViewHolder {
            TextView tvMoodName;
            TextView tvCount;
            View moodColorIndicator;

            ReportViewHolder(View itemView) {
                super(itemView);
                tvMoodName = itemView.findViewById(R.id.tvMoodName);
                tvCount = itemView.findViewById(R.id.tvCount);
                moodColorIndicator = itemView.findViewById(R.id.moodColorIndicator);
            }
        }
    }
}