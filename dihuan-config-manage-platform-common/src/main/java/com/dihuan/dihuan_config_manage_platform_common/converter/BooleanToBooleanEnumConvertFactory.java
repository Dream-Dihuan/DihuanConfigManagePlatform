package com.dihuan.dihuan_config_manage_platform_common.converter;


import com.dihuan.dihuan_config_manage_platform_common.exception.DihuanException;
import com.dihuan.dihuan_config_manage_platform_common.result.ResultCodeEnum;
import com.dihuan.dihuan_config_manage_platform_model.enums.BooleanEnum;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;
import org.springframework.stereotype.Component;

@Component
public class BooleanToBooleanEnumConvertFactory implements ConverterFactory<String, BooleanEnum> {
    @Override
    public <T extends BooleanEnum> Converter<String, T> getConverter(Class<T> targetType) {
        return new Converter<String, T>() {
            @Override
            public T convert(String source) {
                for (T enumConstant : targetType.getEnumConstants()) {
                      if(enumConstant.getStatus().equals(Boolean.valueOf(source))){
                          return enumConstant;
                      }
                  }
                  throw new DihuanException(ResultCodeEnum.ILLEGAL_ENUM_VALUE);
            }
        };
    }
}

/**
 * package site.dihuan.platform.web.admin.custom.converter;
 *
 * import org.springframework.core.convert.converter.Converter;
 * import org.springframework.core.convert.converter.ConverterFactory;
 * import org.springframework.stereotype.Component;
 * import site.dihuan.platform.enums.BaseEnum;
 *
 * @Component
 * public class StringToBaseEnumConverterFactory implements ConverterFactory<String, BaseEnum> {
 *     @Override
 *     public <T extends BaseEnum> Converter<String, T> getConverter(Class<T> targetType) {
 *         return new Converter<String, T>() {
 *             @Override
 *             public T convert(String source) {
 *                 for (T enumConstant : targetType.getEnumConstants()) {
 *                     if(enumConstant.getCode().equals(Integer.valueOf(source))){
 *                         return enumConstant;
 *                     }
 *                 }
 *                 throw new IllegalArgumentException("非法的枚举值："+source);
 *             }
 *         };
 *     }
 * }
 */