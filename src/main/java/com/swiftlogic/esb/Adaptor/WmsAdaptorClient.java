package com.swiftlogic.esb.Adaptor;

import com.swiftlogic.esb.Models.Order;
import com.swiftlogic.esb.Models.PackageRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "wms-adaptor", url = "${adaptors.wms.url:http://localhost:8082}")
public interface WmsAdaptorClient {

    @PostMapping("/wms/packages")
    void addPackageRequest(@RequestBody PackageRequest packageRequest);

    @PostMapping("/wms/packages/status")
    void updatePackageStatus(@RequestBody Order order);

    @DeleteMapping("/wms/packages/{orderId}")
    void removePackage(@PathVariable("orderId") String orderId);
}
