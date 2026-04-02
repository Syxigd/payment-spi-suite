package com.company.payment.spi.factory;

import java.util.Optional;

public interface ExtensionFactory {

    <T> Optional<T> getExtension(Class<T> contractType, Class<? extends T> implementationType);
}
