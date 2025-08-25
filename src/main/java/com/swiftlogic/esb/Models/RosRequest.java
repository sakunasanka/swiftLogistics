package com.swiftlogic.esb.Models;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@Getter
@Setter
public class RosRequest {
    private String address;
    private String orderId;
}
