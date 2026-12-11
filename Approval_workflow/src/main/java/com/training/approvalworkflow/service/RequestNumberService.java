package com.training.approvalworkflow.service;

import java.time.Year;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.stereotype.Service;


@Service
public class RequestNumberService {

    public String next() {
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "REQ-" + Year.now(ZoneOffset.UTC).getValue() + "-" + suffix;
    }
}
