package com.skydss.dataaccess.dji.remotedebug.service;

import com.dji.sdk.common.HttpResultResponse;
import com.skydss.dataaccess.dji.remotedebug.model.enums.RemoteDebugMethodEnum;
import com.skydss.dataaccess.dji.remotedebug.model.param.RemoteDebugParam;

public interface IRemoteDebugService {
    /**
     * 通过命令远程调试机场。
     * @param sn
     * @param serviceIdentifier
     * @param param
     * @return
     */
    HttpResultResponse remoteDebugDock(String sn, RemoteDebugMethodEnum serviceIdentifier, RemoteDebugParam param);
}
