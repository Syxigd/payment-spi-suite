package com.company.payment.spi.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface PayExtension {
    
    String name() default "";
    
    String channel() default "";
    
    String scene() default "";
    
    String bizType() default "";
    
    int order() default 0;
    
    boolean defaultExtension() default false;
}
