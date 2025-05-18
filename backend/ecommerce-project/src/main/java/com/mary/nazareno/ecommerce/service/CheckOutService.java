package com.mary.nazareno.ecommerce.service;

import com.mary.nazareno.ecommerce.dto.PaymentInfo;
import com.mary.nazareno.ecommerce.dto.Purchase;
import com.mary.nazareno.ecommerce.dto.PurchaseResponse;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;

public interface CheckOutService {

    PurchaseResponse placeOrder(Purchase purchase);

    PaymentIntent createPaymentIntent(PaymentInfo paymentInfo)throws StripeException;
}
