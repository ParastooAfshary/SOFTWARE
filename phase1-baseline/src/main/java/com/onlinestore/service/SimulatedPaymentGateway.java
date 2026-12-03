package com.onlinestore.service;

import com.onlinestore.model.Payment;
import com.onlinestore.model.PaymentResult;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Demonstration-only payment gateway; no banking connections are made. */
public class SimulatedPaymentGateway implements PaymentGateway, SimulationControl {
    private final Map<String, String> issuedReferences = new HashMap<>();
    private String nextOutcome = "SUCCESS";
    public void setNextOutcome(String outcome) {
        if (!"SUCCESS".equals(outcome) && !"FAILED".equals(outcome) && !"UNVERIFIED".equals(outcome))
            throw new IllegalArgumentException("Outcome must be SUCCESS, FAILED or UNVERIFIED.");
        nextOutcome = outcome;
    }
    @Override public PaymentResult requestPayment(Payment payment) {
        String outcome = nextOutcome;
        nextOutcome = "SUCCESS";
        if ("FAILED".equals(outcome)) return new PaymentResult(payment.getId(), false, "", "FAILED");
        if ("UNVERIFIED".equals(outcome)) return new PaymentResult(payment.getId(), false, "", "UNVERIFIED");
        String reference = "DEMO-" + UUID.randomUUID();
        issuedReferences.put(payment.getId(), reference);
        return new PaymentResult(payment.getId(), true, reference, "SUCCESS");
    }
    @Override public boolean verifyPayment(Payment payment, PaymentResult result) {
        if (payment == null || result == null || !result.isVerified()
                || !payment.getId().equals(result.getPaymentId())) return false;
        String issued = issuedReferences.remove(payment.getId());
        return issued != null && issued.equals(result.getGatewayReference());
    }
}
