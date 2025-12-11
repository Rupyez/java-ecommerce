package com.rupesh.modal;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class SellerReport {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @OneToOne
    private Seller seller;

    private Long totalEarnings;
    private Long totalSales;
    private Long totalRefunds;
    private Long totalTax;
    private Long netEarnings;
    private Integer totalOrders;
    private Integer cancelOrders;
    private Integer totalTransactions;
}
