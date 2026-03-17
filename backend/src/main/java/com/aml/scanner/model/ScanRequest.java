package com.aml.scanner.model;

import lombok.Data;

@Data
public class ScanRequest {
    
    private String name;
    
    private String nameEn;
    
    private String idType;
    
    private String idNumber;
    
    private String country;
    
    private Double threshold = 0.6;
}
