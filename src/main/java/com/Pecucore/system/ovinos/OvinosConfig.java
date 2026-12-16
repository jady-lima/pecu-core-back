package com.pecucore.system.ovinos;


import com.pecucore.system.core.extensao.AplicacaoAgroCore;
import org.springframework.boot.context.TypeExcludeFilter;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;


@Configuration
@AplicacaoAgroCore("ovinos")
@ComponentScan(
        basePackageClasses = OvinosConfig.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.CUSTOM, classes = TypeExcludeFilter.class
        )
)
public class OvinosConfig{

}


