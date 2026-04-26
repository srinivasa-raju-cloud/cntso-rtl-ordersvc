package com.contoso.retail.ordersvc.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RtlShippingAddress {
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String stateProvince;
    private String postalCode;
    /** ISO 3166-1 alpha-2, e.g. IN, US, GB */
    private String countryCode;
}
