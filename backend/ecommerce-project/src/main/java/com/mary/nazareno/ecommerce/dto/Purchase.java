package com.mary.nazareno.ecommerce.dto;

import com.mary.nazareno.ecommerce.entity.Address;
import com.mary.nazareno.ecommerce.entity.Customer;
import com.mary.nazareno.ecommerce.entity.Order;
import com.mary.nazareno.ecommerce.entity.OrderItem;
import lombok.Data;

import java.util.Set;

@Data
public class Purchase {
    private Customer customer;
    private Address shippingAddress;
    private Address billingAddress;
    private Order order;
    private Set<OrderItem> orderItems;

}
