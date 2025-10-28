package com.example.calmcolorpalette;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.util.Log;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PdfGenerator {

    private static final String TAG = "PdfGenerator";
    private static final int PAGE_WIDTH = 595; // A4 width in points
    private static final int PAGE_HEIGHT = 842; // A4 height in points
    private static final int MARGIN = 30;
    private static final int LINE_SPACING = 20;
    private static final int X_DATE = MARGIN;
    private static final int X_TIME = MARGIN + 120;
    private static final int X_MOOD = MARGIN + 250;

    /**
     * Generates a localized PDF report of mood entries and saves it to internal storage.
     */
    public static File generatePdfReport(Context context, List<MoodEntry> moods) {
        if (moods == null || moods.isEmpty()) {
            return null;
        }

        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();
        int yPosition = MARGIN * 2;

        // --- 1. Title and Header Setup ---
        paint.setColor(Color.BLUE);
        paint.setTextSize(24);
        canvas.drawText(context.getString(R.string.weekly_mood_report_title), MARGIN, yPosition, paint);
        yPosition += LINE_SPACING * 2;

        paint.setColor(Color.DKGRAY);
        paint.setTextSize(12);
        String generatedOn = context.getString(R.string.report_generated_on) + " " +
                new SimpleDateFormat("dd MMM, yyyy h:mm a", Locale.getDefault()).format(new Date());
        canvas.drawText(generatedOn, MARGIN, yPosition, paint);
        yPosition += LINE_SPACING * 2;

        SimpleDateFormat dateFormatter = new SimpleDateFormat("dd/MM/yy", Locale.getDefault());
        SimpleDateFormat timeFormatter = new SimpleDateFormat("h:mm a", Locale.getDefault());


        // --- Helper function to draw the table header on any page ---
        int headerY = drawTableHeader(context, canvas, paint, yPosition);
        yPosition = headerY;


        // --- 3. Mood Entries (Data) ---
        paint.setFakeBoldText(false);
        paint.setTextSize(12);

        for (MoodEntry entry : moods) {
            if (yPosition > PAGE_HEIGHT - MARGIN) {
                document.finishPage(page);
                pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, document.getPages().size() + 1).create();
                page = document.startPage(pageInfo);
                canvas = page.getCanvas();
                yPosition = MARGIN * 2;

                headerY = drawTableHeader(context, canvas, paint, yPosition);
                yPosition = headerY;
                paint.setFakeBoldText(false);
                paint.setTextSize(12);
            }

            Date entryDate = new Date(entry.getTimestamp());
            // ⭐️ Note: Assuming LocalizationHelper.getLocalizedMoodName exists and works
            String localizedMood = LocalizationHelper.getLocalizedMoodName(context, entry.getMood());

            // Draw Date
            paint.setColor(Color.BLACK);
            canvas.drawText(dateFormatter.format(entryDate), X_DATE, yPosition, paint);

            // Draw Time
            paint.setColor(Color.GRAY);
            canvas.drawText(timeFormatter.format(entryDate), X_TIME, yPosition, paint);

            // Draw Mood Name (Colored)
            try {
                paint.setColor(Color.parseColor(entry.getColorCode()));
            } catch (Exception e) {
                paint.setColor(Color.MAGENTA); // Fallback color
            }
            canvas.drawText(localizedMood, X_MOOD, yPosition, paint);

            yPosition += LINE_SPACING;
        }

        document.finishPage(page);

        // 5. Save the PDF File
        // ⭐️ IMPORTANT: This uses context.getFilesDir() and the "reports" folder.
        // This path is now correctly configured in file_paths.xml.
        File folder = new File(context.getFilesDir(), "reports");
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String fileName = "MoodReport_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ENGLISH).format(new Date()) + ".pdf";
        File file = new File(folder, fileName);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            document.writeTo(fos);
            document.close();
            Log.d(TAG, "PDF saved successfully to: " + file.getAbsolutePath());
            return file;
        } catch (IOException e) {
            Log.e(TAG, "Error writing PDF file", e);
            Toast.makeText(context, context.getString(R.string.pdf_error_saving) + " " + e.getMessage(), Toast.LENGTH_LONG).show();
            document.close();
            return null;
        } catch (SecurityException e) {
            Log.e(TAG, "Storage permission or FileProvider configuration error.", e);
            Toast.makeText(context, context.getString(R.string.pdf_error_storage), Toast.LENGTH_LONG).show();
            document.close();
            return null;
        }
    }

    private static int drawTableHeader(Context context, Canvas canvas, Paint paint, int startY) {
        paint.setColor(Color.BLACK);
        paint.setTextSize(14);
        paint.setFakeBoldText(true);
        int y = startY;

        canvas.drawText(context.getString(R.string.pdf_header_date), X_DATE, y, paint);
        canvas.drawText(context.getString(R.string.pdf_header_time), X_TIME, y, paint);
        canvas.drawText(context.getString(R.string.pdf_header_mood), X_MOOD, y, paint);
        y += LINE_SPACING + 5;

        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, paint);
        y += 15;

        return y;
    }
}