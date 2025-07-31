package com.skydss.dataaccess.dji.manage.model.enums;

import com.dji.sdk.cloudapi.config.ConfigScopeEnum;
import com.skydss.dataaccess.dji.manage.service.IRequestsConfigService;
import com.skydss.dataaccess.dji.manage.service.impl.ConfigProductServiceImpl;
import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * @version 1.3
 */
@Getter
public enum CustomizeConfigScopeEnum {

    PRODUCT(ConfigScopeEnum.PRODUCT, ConfigProductServiceImpl.class);

    ConfigScopeEnum scope;

    Class<? extends IRequestsConfigService> clazz;

    CustomizeConfigScopeEnum(ConfigScopeEnum scope, Class<? extends IRequestsConfigService> clazz) {
        this.scope = scope;
        this.clazz = clazz;
    }

    public static Optional<CustomizeConfigScopeEnum> find(String scope) {
        return Arrays.stream(CustomizeConfigScopeEnum.values()).filter(scopeEnum -> scopeEnum.scope.getScope().equals(scope)).findAny();
    }
}
