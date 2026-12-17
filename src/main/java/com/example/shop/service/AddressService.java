package com.example.shop.service;
import com.example.shop.dto.Dtos.*;
import com.example.shop.entity.*;
import com.example.shop.exception.*;
import com.example.shop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
@Service @RequiredArgsConstructor @Transactional
public class AddressService {
    private final AddressRepository addresses;
    private final UserService users;

    public AddressResponse add(String email, AddressRequest r) {
        Address a = new Address();
        a.setUser(users.current(email));
        a.setLine1(r.line1());
        a.setCity(r.city());
        a.setState(r.state());
        a.setPincode(r.pincode());
        return dto(addresses.save(a));
    }
    @Transactional(readOnly = true)
    public List<AddressResponse> list(String email) {
        return addresses.findByUserId(users.current(email).getId()).stream().map(this::dto).toList();
    }
    private AddressResponse dto(Address a) {
        return new AddressResponse(a.getId(), a.getLine1(), a.getCity(), a.getState(), a.getPincode());
    }
}
