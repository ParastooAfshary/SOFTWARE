package com.onlinestore;
import com.onlinestore.model.*;
import com.onlinestore.service.*;
import java.math.BigDecimal;
import java.util.List;
public class SolidContractTest {
    private static int checks;
    private static void check(boolean ok) { checks++; if (!ok) throw new AssertionError("Contract failure"); }
    public static void main(String[] args) {
        PasswordHasher hasher = new Pbkdf2PasswordHasher();
        String hash = hasher.hash("testpass123");
        check(hasher.verify("testpass123", hash));
        check(!hasher.verify("wrong", hash));
        check(!hash.equals(hasher.hash("testpass123")));
        check(!hasher.verify("testpass123", "invalid"));
        Address address = new Address("A", "N", "1234567", "P", "C", "S", "Z");
        Order order = new Order("O", "U", List.of(new OrderItem("P", "Book", BigDecimal.TEN, 2)), address);
        PaymentOrderAccess access = new PaymentOrderAccess() {
            public Order getOrderForCustomer(String user, String id) { return order; }
            public Order findOrderForPayment(String id) { return order; }
        };
        PaymentGateway rejected = new PaymentGateway() {
            public PaymentResult requestPayment(Payment p) { return new PaymentResult(p.getId(), false, "", "FAILED"); }
            public boolean verifyPayment(Payment p, PaymentResult r) { return false; }
        };
        Payment fail = new PaymentService(access, rejected).startPayment("U", "O");
        check(fail.getStatus() == PaymentStatus.FAILED);
        check(order.getStatus() == OrderStatus.PAYMENT_FAILED);
        PaymentGateway accepted = new PaymentGateway() {
            public PaymentResult requestPayment(Payment p) { return new PaymentResult(p.getId(), true, "TEST", "SUCCESS"); }
            public boolean verifyPayment(Payment p, PaymentResult r) { return r.isVerified() && p.getId().equals(r.getPaymentId()); }
        };
        Payment ok = new PaymentService(access, accepted).retryPayment("U", "O");
        check(ok.getStatus() == PaymentStatus.SUCCESS);
        check(order.getStatus() == OrderStatus.PAID);
        System.out.println("PASS: " + checks + " SOLID contract checks.");
    }
}
