package com.example.nonprofit;

public final class ReceiptSender {
    public String donorReceipt(String donor, double amount) {
        return "Receipt for " + donor + ": donation recorded at $" + String.format("%.2f", amount);
    }
    public String volunteerReminder(String volunteer, String shift) {
        return "Reminder for " + volunteer + ": volunteer shift " + shift;
    }
    public String campaignReport(String campaign, int donors) {
        return campaign + " campaign report: " + donors + " donors acknowledged";
    }
}
