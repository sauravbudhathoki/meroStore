package com.merostore.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

 @Column(length = 200)
    private String name;

 private String sku;

    @Column(columnDefinition = "text",length = 1000)
    private String description;

    private Long price;

    private String currency;

    private Integer stock;

    private String imageName;

    @Version
    private Long version;
}
