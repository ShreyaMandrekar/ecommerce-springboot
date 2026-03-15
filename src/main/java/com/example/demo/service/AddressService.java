package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Address;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repo.Addressrepo;

@Service
public class AddressService {

    @Autowired
    private Addressrepo addressrepo;

    public List<Address> getUserAddresses(User user) {
        return addressrepo.findByUser(user);
    }

    public Address getAddressForUser(int id, User user) {
        Address address = addressrepo.findByIdAndUser(id, user);
        if (address == null) {
            throw new ResourceNotFoundException("Address not found or access denied");
        }
        return address;
    }

    public void save(Address address, User user) {
        address.setUser(user);
        addressrepo.save(address);
    }

    public void delete(int id, User user) {
        Address address = getAddressForUser(id, user);
        addressrepo.delete(address);
    }
}

