package com.materialmitra.dto;

import com.materialmitra.entity.User;

import lombok.Getter;

@Getter
public class SupplierOption {

    private final Long id;
    private final String name;

    public SupplierOption(User u) {
        this.id = u.getId();
        this.name = u.getName();
    }
}