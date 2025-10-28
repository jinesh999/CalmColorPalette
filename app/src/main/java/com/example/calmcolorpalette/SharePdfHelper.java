package com.example.calmcolorpalette;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import java.io.File;

/**
 * Utility class to handle the sharing of the generated PDF file using an Android Intent.
 * This version specifically targets the Gmail application for sharing.
 */
public class SharePdfHelper {

    private static final String FILE_PROVIDER_AUTHORITY = "com.example.calmcolorpalette.fileprovider";

    /**
     * Creates and launches an Intent to share the specified File (PDF) via the Gmail app.
     */
    public static void shareFile(Context context, File file, String recipientEmail, String subject) {
        try {
            // 1. Get a content URI using FileProvider
            Uri fileUri = FileProvider.getUriForFile(
                    context,
                    FILE_PROVIDER_AUTHORITY,
                    file
            );

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf");

            // 3. Attach the URI and Grant permissions
            shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            // Force the Intent to open the Gmail app
            shareIntent.setPackage("com.google.android.gm");

            // 4. Set Email specifics
            if (!recipientEmail.isEmpty()) {
                shareIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{recipientEmail});
            }
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, subject);

            // 5. Check if Gmail is installed
            if (shareIntent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(shareIntent);
            } else {
                Toast.makeText(context, "Gmail app not found or could not be launched.", Toast.LENGTH_LONG).show();
            }

        } catch (IllegalArgumentException e) {
            Toast.makeText(context, "Error: Check FileProvider configuration or file path.", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        } catch (Exception e) {
            Toast.makeText(context, "Error during sharing: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}