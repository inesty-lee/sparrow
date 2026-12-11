package org.clean.system.wechat.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 消息发送时的粉丝选项，附带系统用户绑定信息。
 */
@Data
public class WeChatFanOptionVO {

    private String openId;
    private String nickname;
    private String avatar;
    private String remark;
    private Integer subscribeStatus;
    private LocalDateTime subscribeTime;

    /** 是否已绑定系统用户 */
    private Boolean bound;
    private Long userId;
    private String username;
    private String realName;
    private String phone;
}
