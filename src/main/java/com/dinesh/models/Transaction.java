package com.dinesh.models;

import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Entity
@Data
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title must not be blank")
    private String title;

    @NotNull(message = "Amount must not be null")
    private Double amount;

    @NotBlank(message = "Type must not be blank (income/expense)")
    private String type;

    @NotBlank(message = "Category must not be blank")
    private String category;

    @NotNull(message = "Date must not be null")
    private Date date;
    
    private String description;

    @NotBlank(message = "User ID must not be blank")
    private String userId;
}
