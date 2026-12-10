package com.example.nonprofit;

import java.io.IOException;

public final class NonprofitService {
    public enum Decision { RECHARGE_AND_NOTIFY, NO_ACTION }
    private final InfraiClient infrai;
    private final double triggerBalance;
    private final double rechargeAmount;

    public NonprofitService(InfraiClient infrai, double triggerBalance, double rechargeAmount) {
        this.infrai = infrai;
        this.triggerBalance = triggerBalance;
        this.rechargeAmount = rechargeAmount;
    }

    public Decision decide(double balance) { return balance <= triggerBalance ? Decision.RECHARGE_AND_NOTIFY : Decision.NO_ACTION; }

    public String protectService(double balance, String operatorEmail, boolean send)
            throws IOException, InterruptedException, InfraiException {
        if (decide(balance) == Decision.NO_ACTION) return "NO_ACTION";
        if (send) {
            infrai.configureAutorecharge(triggerBalance, rechargeAmount);
            infrai.sendEmail(operatorEmail, "Nonprofit balance protection configured",
                    "Automatic recharge is configured for the community service.");
        }
        return "RECHARGE_AND_NOTIFY";
    }
}
