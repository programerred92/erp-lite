package com.magicbox.erp_lite.domain.ports;

import com.magicbox.erp_lite.domain.customer.CustomerInfo;

import java.util.Optional;

public interface CustomerProviderService {

    Optional<CustomerInfo> findById(Long id);
    boolean existsById(Long id);
}
