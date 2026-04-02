package com.company.payment.spi.spring;

import com.company.payment.spi.exception.PaymentSpiException;
import com.company.payment.spi.factory.ExtensionFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.ListableBeanFactory;

import java.util.Optional;

public class SpringBeanExtensionFactory implements ExtensionFactory {

    private final ListableBeanFactory beanFactory;
    private final ExtensionFactory delegate;

    public SpringBeanExtensionFactory(ListableBeanFactory beanFactory, ExtensionFactory delegate) {
        this.beanFactory = beanFactory;
        this.delegate = delegate;
    }

    @Override
    public <T> Optional<T> getExtension(Class<T> contractType, Class<? extends T> implementationType) {
        T matchedBean = null;
        for (String beanName : beanFactory.getBeanNamesForType(contractType, false, false)) {
            T candidate = beanFactory.getBean(beanName, contractType);
            if (!implementationType.equals(AopUtils.getTargetClass(candidate))) {
                continue;
            }
            if (matchedBean != null) {
                throw new PaymentSpiException("Multiple Spring beans found for extension type " + implementationType.getName());
            }
            matchedBean = candidate;
        }
        if (matchedBean != null) {
            return Optional.of(matchedBean);
        }
        return delegate.getExtension(contractType, implementationType);
    }
}
