package com.company.productorder.service;

import com.company.productorder.dto.request.AddressRequest;
import com.company.productorder.dto.response.AddressResponse;

import java.util.List;

public interface AddressService {

    AddressResponse create(Long userId, AddressRequest request);

    List<AddressResponse> getAll(Long userId);

    AddressResponse update(Long userId, Long addressId, AddressRequest request);

    void delete(Long userId, Long addressId);
}