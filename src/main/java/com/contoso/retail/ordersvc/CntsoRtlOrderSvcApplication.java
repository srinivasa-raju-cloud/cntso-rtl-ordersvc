package com.contoso.retail.ordersvc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * cntso-rtl-ordersvc — Contoso Retail Order Management Service.
 *
 * <p>Microservice responsible for the full retail order lifecycle:
 * create → confirm → process → ship → deliver / cancel.
 *
 * <p>Backing store: in-memory ConcurrentHashMap (no DB required).
 * Production replacement: swap {@code OrderRepository} impl for JPA/CosmosDB.
 *
 * @author  Contoso Retail Platform Engineering
 * @version 1.0.0
 * @since   2024-01
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class CntsoRtlOrderSvcApplication {

    public static void main(String[] args) {
        SpringApplication.run(CntsoRtlOrderSvcApplication.class, args);
    }
}
