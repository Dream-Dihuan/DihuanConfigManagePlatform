package com.dihuan.dihuan_config_manage_platform_common.config;



import com.dihuan.dihuan_config_manage_platform_common.converter.BooleanToBooleanEnumConvertFactory;
import com.dihuan.dihuan_config_manage_platform_common.converter.StringToBaseEnumConverterFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
public class WebMvcConfiguration implements WebMvcConfigurer {

    @Autowired
    private StringToBaseEnumConverterFactory stringToBaseEnumConverterFactory;

    @Autowired
    private BooleanToBooleanEnumConvertFactory booleanToBooleanEnumConvertFactory;



    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverterFactory(this.stringToBaseEnumConverterFactory);
        registry.addConverterFactory(this.booleanToBooleanEnumConvertFactory);
    }

}
