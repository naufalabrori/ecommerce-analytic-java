package com.ecommerce.analytics.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerSegmentation {
    private List<CustomerInsight> vipCustomers;
    private List<CustomerInsight> regularCustomers;
    private List<CustomerInsight> occasionalCustomers;
}