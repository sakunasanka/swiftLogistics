package com.swiftlogic.esb.Interface;

import org.springframework.stereotype.Service;

@Service
public class TransformationService {

    //simulate the go call for now

    public String transformOrder(String orderData) {
        //TODO implement original client
        System.out.println("ESB: Calling for go transformation");
        String transformedOrder = orderData.toUpperCase();
        System.out.println("ESB: Transformed order: " + transformedOrder);
        return transformedOrder;
    }
}
