package com.it_springboot.entity;

import lombok.Data;

import java.util.List;

@Data
public class PageData<T> {
    private List<T> list;
    private int total;
}
