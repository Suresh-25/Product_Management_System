package com.company.productorder.service.impl;

import com.company.productorder.dto.request.AddressRequest;
import com.company.productorder.dto.response.AddressResponse;
import com.company.productorder.entity.Address;
import com.company.productorder.exception.BadRequestException;
import com.company.productorder.exception.ResourceNotFoundException;
import com.company.productorder.mapper.AddressMapper;
import com.company.productorder.repository.AddressRepository;
import com.company.productorder.repository.OrderRepository;
import com.company.productorder.repository.UserRepository;
import com.company.productorder.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final AddressMapper addressMapper;

    @Override
    @Transactional
    public AddressResponse create(Long userId, AddressRequest request) {
        Address address = new Address();
        address.setUser(userRepository.getReferenceById(userId));
        apply(address, request);
        return addressMapper.toResponse(addressRepository.save(address));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAll(Long userId) {
        return addressRepository.findByUserId(userId).stream().map(addressMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public AddressResponse update(Long userId, Long addressId, AddressRequest request) {
        Address address = find(userId, addressId);
        apply(address, request);
        return addressMapper.toResponse(address);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long addressId) {
        Address address = find(userId, addressId);
        if (orderRepository.existsByAddressId(addressId)) {
            throw new BadRequestException("Address is used by an existing order and cannot be deleted");
        }
        addressRepository.delete(address);
    }

    private Address find(Long userId, Long addressId) {
        return addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", addressId));
    }

    private void apply(Address address, AddressRequest request) {
        address.setLine1(request.line1().trim());
        address.setLine2(request.line2());
        address.setCity(request.city().trim());
        address.setState(request.state().trim());
        address.setPostalCode(request.postalCode().trim());
        address.setCountry(request.country().trim());
    }
}