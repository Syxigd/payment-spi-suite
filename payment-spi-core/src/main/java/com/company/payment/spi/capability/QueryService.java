package com.company.payment.spi.capability;

import com.company.payment.spi.model.QueryRequest;
import com.company.payment.spi.model.QueryResult;
import com.company.payment.spi.model.PaymentContext;

public interface QueryService {
    
    QueryResult query(QueryRequest request, PaymentContext context);
}
