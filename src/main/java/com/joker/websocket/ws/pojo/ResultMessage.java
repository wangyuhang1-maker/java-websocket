package com.joker.websocket.ws.pojo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

@Data
public class ResultMessage {
    @JSONField(name = "isSystem")
    private boolean isSystem;
    private String fromName;
    private Object message;
}
