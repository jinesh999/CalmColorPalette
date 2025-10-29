package com.example.calmcolorpalette;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import java.io.File;

/**
 * Utility class to handle the sharing of the generated PDF file using an Android Intent.
 * FIX: This version uses an Intent Chooser to allow the user to select any email/sharing app.
 */
public class SharePdfHelper {

    // IMPORTANT: Ensure this matches the authority in AndroidManifest.xml and file_paths.xml
    private static final String FILE_PROVIDER_AUTHORITY = "com.example.calmcolorpalette.fileprovider";

    /**
     * Creates and launches an Intent to share the specified File (PDF) using a chooser.
     */
    public static void shareFile(Context context, File file, String recipientEmail, String subject) {
        try {
            // 1. Get a content URI using FileProvider (This fixes the 'File Provider Error')
            Uri fileUri = FileProvider.getUriForFile(
                    context,
                    FILE_PROVIDER_AUTHORITY,
                    file
            );

            // 2. Setup the Intent
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("application/pdf"); // MIME type for PDF

            // 3. Attach the URI and Grant permissions
            shareIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            // 4. Set Email specifics (optional, but helpful for pre-filling email clients)
            if (!recipientEmail.isEmpty()) {
                shareIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{recipientEmail});
            }
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, subject);

            // NOTE: We REMOVE shareIntent.setPackage("com.google.android.gm");

            // 5. Create a Chooser to let the user select ANY installed app (Gmail, Outlook, WhatsApp, etc.)
            Intent chooser = Intent.createChooser(shareIntent, "Share your Mood Report");

            // 6. Check if ANY activity can handle the intent
            if (shareIntent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(chooser);
            } else {
                Toast.makeText(context, "No app found to share the file.", Toast.LENGTH_LONG).show();
            }

        } catch (IllegalArgumentException e) {
            // Catches the error if the FileProvider Authority or file path is wrong
            Toast.makeText(context, "Error: Check FileProvider configuration or file path.", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        } catch (Exception e) {
            Toast.makeText(context, "Error during sharing: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}