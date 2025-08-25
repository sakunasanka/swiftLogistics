package com.swiftlogic.esb.Models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PackageRequest {
    private String packageId;
    private String orderId;
    private Double weight;
    private String dimensions;
    private String customerId;
}
