package com.example;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.time.LocalDateTime;

@Path("/submit")
public class FormHandler {

    // --- CONFIGURATION ---
    // Use your 16-character Google App Password (no spaces)
    private final String SMTP_USER = "pallavsharma430@gmail.com"; 
    private final String APP_PASSWORD = "qrqa mxbs jkam kdlz"; 
    private final String FILE_PATH = "D:\\Study\\tomcat\\webapps\\work\\submissions.txt";

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response processForm(String jsonInput) {
        
        // 1. Capture the current data from the JSON payload
        String currentName = extractValue(jsonInput, "userName");
        String currentEmail = extractValue(jsonInput, "userEmail");
        String currentComment = extractValue(jsonInput, "userComments");

        // Console Log for Debugging
        System.out.println("New Submission from: " + currentName + " (" + currentEmail + ")");

        // 2. Save to local file
        try (FileWriter fw = new FileWriter(FILE_PATH, true);
             PrintWriter out = new PrintWriter(fw)) {
            out.println(LocalDateTime.now() + " | " + jsonInput);
        } catch (IOException e) {
            System.err.println("File Save Error: " + e.getMessage());
        }

        // 3. Send Email to person
        if (currentEmail != null && currentEmail.contains("@")) {
            String subject = "Hi " + currentName + ", we received your comment!";
            String body = "Hello " + currentName + ",\n\n" +
                          "Thank you for contacting us. We received your comment:\n" +
                          "\"" + currentComment + "\"\n\n" +
                          "We will reach out to you at " + currentEmail + " if needed.";
            
            sendEmail(currentEmail, subject, body);
        }


        return Response.ok("{\"status\":\"Success\", \"message\":\"Thanks " + currentName + "! Email sent to " + currentEmail + "\"}").build();
    }

    private void sendEmail(String to, String subject, String bodyText) {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SMTP_USER, APP_PASSWORD);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SMTP_USER));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(bodyText);
            Transport.send(message);
            System.out.println("Email successfully sent to: " + to);
        } catch (MessagingException e) {
            System.err.println("Email Error: " + e.getMessage());
        }
    }

    // Helper method to pull values from raw JSON string
    private String extractValue(String json, String key) {
        try {
            String searchKey = "\"" + key + "\":\"";
            int start = json.indexOf(searchKey) + searchKey.length();
            int end = json.indexOf("\"", start);
            return json.substring(start, end);
        } catch (Exception e) {
            return "Unknown";
        }
    }
}
