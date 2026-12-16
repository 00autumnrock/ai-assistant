package com.shanyangcode.common.utils;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.shanyangcode.common.constant.SnowflakeConstant;

public class SnowflakeUtil {
    private static final Snowflake SNOWFLAKE = IdUtil.getSnowflake(
            SnowflakeConstant.WORKER_ID, SnowflakeConstant.DATA_CENTER_ID);

    public static long nextId() {
        return SNOWFLAKE.nextId();
    }
}
