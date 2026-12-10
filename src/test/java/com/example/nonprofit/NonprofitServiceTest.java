package com.example.nonprofit;

public final class NonprofitServiceTest {
    public static void main(String[] args) throws Exception {
        InfraiClient client = new InfraiClient("test", "https://api.infrai.cc");
        NonprofitService service = new NonprofitService(client, 25.00, 100.00);
        require(service.decide(12.00) == NonprofitService.Decision.RECHARGE_AND_NOTIFY, "low balance must trigger protection");
        require(service.decide(40.00) == NonprofitService.Decision.NO_ACTION, "healthy balance must remain untouched");
        System.out.println("NonprofitServiceTest passed");
    }
    private static void require(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
}
