package com.mary.nazareno.ecommerce.service;

import com.mary.nazareno.ecommerce.dto.PaymentInfo;
import com.mary.nazareno.ecommerce.dto.Purchase;
import com.mary.nazareno.ecommerce.dto.PurchaseResponse;
import com.mary.nazareno.ecommerce.entity.Customer;
import com.mary.nazareno.ecommerce.entity.Order;
import com.mary.nazareno.ecommerce.entity.OrderItem;
import com.mary.nazareno.ecommerce.repository.CustomerRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CheckOutServiceImpl implements CheckOutService{
    private CustomerRepository customerRespository;

    public CheckOutServiceImpl(CustomerRepository customerRespository,
                               @Value("${stripe.key.secret") String secretKey){
        this.customerRespository = customerRespository;

        //initialize  Stripe API with secret Key
        Stripe.apiKey = secretKey;
    }
    @Override
    @Transactional
    public PurchaseResponse placeOrder(Purchase purchase) {

        //retrieve the order info from dto
        Order order = purchase.getOrder();

        //generate tracking number
        String orderTrackingNumber = generateOrderTrackingNumber();
        order.setOrderTrackingNumber(orderTrackingNumber);

        //populate order with orderItems
        Set<OrderItem> orderItems = purchase.getOrderItems();
        orderItems.forEach(item -> order.add(item));

       //populate order with billingAddress and shippingAddress
        order.setBillingAddress(purchase.getBillingAddress());
        order.setShippingAddress(purchase.getShippingAddress());

        //populate customer with order
        Customer customer = purchase.getCustomer();

        //check if it's an existing customer
        String theEmail = customer.getEmail();

        Customer customerDb = customerRespository.findByEmail(theEmail);

        if(customerDb != null ){
            //if found, assigned it accordingly
            customer = customerDb;
        }
        customer.add(order);

        //save to the database
        customerRespository.save(customer);
        //return a response
        return new PurchaseResponse(orderTrackingNumber);
    }

    @Override
    public PaymentIntent createPaymentIntent(PaymentInfo paymentInfo) throws StripeException {
        List<String> paymentMethodTypes = new ArrayList<>();
        paymentMethodTypes.add("card");
        Map<String, Object> params  = new HashMap<>();
        params.put("amount", paymentInfo.getAmount());
        params.put("currency", paymentInfo.getAmount());
        params.put("payment_method_types", paymentMethodTypes);
        return PaymentIntent.create(params);
    }

    private String generateOrderTrackingNumber() {
        //generate a random UUI number (UUID v4)
        return UUID.randomUUID().toString();
    }
}
