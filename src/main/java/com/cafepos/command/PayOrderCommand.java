package com.cafepos.command;

import com.cafepos.payment.PaymentStrategy;
import com.cafepos.checkout.TaxPolicy;

public final class PayOrderCommand implements Command {
    private final OrderService service;
    private final PaymentStrategy strategy;
    private final TaxPolicy taxPolicy;

    public PayOrderCommand(OrderService service, PaymentStrategy strategy, TaxPolicy taxPolicy) {
        this.service = service;
        this.strategy = strategy;
        this.taxPolicy = taxPolicy;
    }

    @Override
    public void print(String receiptText) {

    }

    @Override
    public void execute() {
        service.pay(strategy, taxPolicy.getRatePercent());
    }
}
