package com.company.payment.spi.capability;

import com.company.payment.spi.annotation.SPI;
import com.company.payment.spi.model.PaymentContext;
import com.company.payment.spi.model.QueryRequest;
import com.company.payment.spi.model.QueryResult;

@SPI("query")
public interface QueryService {

    QueryResult query(QueryRequest request, PaymentContext context);
}
