package com.example.nonprofit;

public final class NonprofitServiceDemo {
    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        boolean send = false;
        String recipient = null;
        for (int i = 0; i < args.length; i++) {
            if ("--send".equals(args[i])) {
                send = true;
            } else if ("--to".equals(args[i]) && i + 1 < args.length) {
                recipient = args[++i];
            } else {
                throw new IllegalArgumentException("Usage: [--send --to <email>]");
            }
        }
        if (send && (recipient == null || recipient.isBlank())) {
            throw new IllegalArgumentException("--to <email> is required with --send");
        }
        InfraiClient client = new InfraiClient(key == null ? "" : key, "https://api.infrai.cc");
        NonprofitService service = new NonprofitService(client, 25.00, 100.00);
        String result = service.protectService(12.00, recipient, send);
        ReceiptSender messages = new ReceiptSender();
        System.out.println(result);
        System.out.println(messages.donorReceipt("Community donor", 50.00));
        System.out.println(messages.volunteerReminder("Mina", "Saturday 09:00"));
        System.out.println(messages.campaignReport("Winter meals", 18));
    }
}
