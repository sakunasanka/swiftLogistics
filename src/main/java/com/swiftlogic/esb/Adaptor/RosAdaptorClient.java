package com.swiftlogic.esb.Adaptor;

import com.swiftlogic.esb.Models.Order;
import com.swiftlogic.esb.Models.RosRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ros-adaptor", url = "${adaptors.ros.url:http://localhost:8083}")
public interface RosAdaptorClient {

    @PostMapping("/ros/delivery-points")
    void addDeliveryPoints(@RequestBody RosRequest rosRequest);

    @PostMapping("/ros/routes/optimize")
    void optimizeRoutes(@RequestBody Order order);

    @DeleteMapping("/ros/delivery-points/{orderId}")
    void removeDeliveryPoints(@PathVariable("orderId") String orderId);
}
