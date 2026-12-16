package com.shanyangcode.common.utils;

import com.shanyangcode.common.constant.CommonConstant;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 用户在线状态工具类
 *
 * 判断依据：Redis 中是否存在 {@code user::offline:{userId}} 离线时间标记。
 * 用户上线（登录）时会清除该标记，下线（断开连接）时会写入该标记。
 */
public class OnlineStatusUtil {

    private OnlineStatusUtil() {
    }

    /**
     * 判断用户是否离线
     *
     * @param stringRedisTemplate Redis 模板
     * @param userId              用户 ID
     * @return true 表示用户离线；false 表示在线或无法判断
     */
    public static boolean isUserOffline(StringRedisTemplate stringRedisTemplate, Long userId) {
        if (stringRedisTemplate == null || userId == null) {
            return true;
        }
        String key = CommonConstant.OFFLINE_KEY_REDIS + userId;
        String offlineTime = stringRedisTemplate.opsForValue().get(key);
        return StringUtils.isNotBlank(offlineTime);
    }
}
