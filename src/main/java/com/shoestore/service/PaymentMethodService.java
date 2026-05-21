package com.shoestore.service;

import com.shoestore.entity.PaymentMethod;
import java.util.List;

public interface PaymentMethodService {
    List<PaymentMethod> findAll();
}
