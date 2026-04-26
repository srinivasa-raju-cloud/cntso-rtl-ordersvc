package com.contoso.retail.ordersvc.model.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RtlShippingAddressRequest {

    @NotBlank
    @Size(max = 200)
    private String addressLine1;

    private String addressLine2;

    @NotBlank @Size(max = 100)
    private String city;

    @NotBlank @Size(max = 100)
    private String stateProvince;

    @NotBlank @Size(max = 20)
    private String postalCode;

    @NotBlank
    @Size(min = 2, max = 2, message = "countryCode must be ISO 3166-1 alpha-2, e.g. IN")
    private String countryCode;
}
