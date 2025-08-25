package com.swiftlogic.esb.Adaptor;

import com.swiftlogic.esb.Models.Order;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "cms-adaptor", url = "${adaptors.cms.url:http://localhost:8000}")
public interface CmsAdaptorClient {

    @PostMapping("/cms/orders")
    void createOrder(@RequestBody Order order);

    @PostMapping("/cms/orders/update")
    void updateOrder(@RequestBody Order order);

    @DeleteMapping("/cms/orders/{orderId}")
    void cancelOrder(@PathVariable("orderId") String orderId);
}
