package com.hxx.gym.common.mq;

import java.io.Serializable;
import java.util.List;

/**
 * 缓存失效消息 — 通过MQ异步通知各服务删除/刷新缓存
 */
public class CacheInvalidateMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 缓存key列表 */
    private List<String> cacheKeys;

    /** 操作类型：DELETE / REFRESH */
    private String action;

    /** 来源服务 */
    private String sourceService;

    /** 时间戳 */
    private long timestamp;

    public CacheInvalidateMessage() {
    }

    public CacheInvalidateMessage(List<String> cacheKeys, String action, String sourceService) {
        this.cacheKeys = cacheKeys;
        this.action = action;
        this.sourceService = sourceService;
        this.timestamp = System.currentTimeMillis();
    }

    public List<String> getCacheKeys() { return cacheKeys; }
    public void setCacheKeys(List<String> cacheKeys) { this.cacheKeys = cacheKeys; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getSourceService() { return sourceService; }
    public void setSourceService(String sourceService) { this.sourceService = sourceService; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    @Override
    public String toString() {
        return "CacheInvalidateMessage{keys=" + cacheKeys + ", action=" + action + ", source=" + sourceService + "}";
    }
}
