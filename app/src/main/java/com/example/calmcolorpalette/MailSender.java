package com.example.calmcolorpalette;

import android.os.AsyncTask;
import android.util.Log;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.File; // ⭐️ NEW IMPORT
import java.util.Properties;

// IMPORTANT: Requires the user to enable 2FA on their Gmail and generate an App Password.
public class MailSender extends AsyncTask<String, Void, Boolean> {

    // NOTE: Replace with actual App Password and Sender Email
    private static final String SENDER_EMAIL = "your_app_email@gmail.com";
    private static final String SENDER_PASSWORD = "your_generated_app_password";
    private static final String TAG = "MailSender";

    private final String recipientEmail;
    private final String subject;
    private final String body;
    private final File pdfFile; // ⭐️ NEW: Field to hold the PDF file

    // ⭐️ UPDATED CONSTRUCTOR: Added File parameter for attachment
    public MailSender(String recipientEmail, String subject, String body, File pdfFile) {
        this.recipientEmail = recipientEmail;
        this.subject = subject;
        this.body = body;
        this.pdfFile = pdfFile; // Store the file reference
    }

    // Original constructor (kept for backward compatibility, although not used for PDF)
    public MailSender(String recipientEmail, String subject, String body) {
        this(recipientEmail, subject, body, null);
    }

    @Override
    protected Boolean doInBackground(String... params) {
        // Properties for Gmail SMTP
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.socketFactory.port", "465");
        props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.port", "465");

        Session session = Session.getDefaultInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject(subject);

            // ⭐️ NEW LOGIC: Use MimeMultipart for body and attachment

            // 1. Create the message body part (Text/HTML)
            MimeBodyPart messageBodyPart = new MimeBodyPart();
            messageBodyPart.setContent(body, "text/html; charset=utf-8");

            // 2. Create the Multipart
            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(messageBodyPart);

            // 3. Add Attachment if file is provided
            if (pdfFile != null && pdfFile.exists()) {
                MimeBodyPart attachmentPart = new MimeBodyPart();
                DataSource source = new FileDataSource(pdfFile);
                attachmentPart.setDataHandler(new DataHandler(source));
                attachmentPart.setFileName(pdfFile.getName());
                multipart.addBodyPart(attachmentPart);
                Log.d(TAG, "Attaching file: " + pdfFile.getAbsolutePath());
            }

            // 4. Set the complete message content
            message.setContent(multipart);

            // Send the email
            Transport.send(message);
            Log.d(TAG, "Email sent successfully to: " + recipientEmail);
            return true;
        } catch (MessagingException e) {
            Log.e(TAG, "Email sending failed: " + e.toString());
            e.printStackTrace();
            return false;
        }
    }
}