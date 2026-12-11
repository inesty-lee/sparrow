package org.clean.system.wechat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "网页授权用户信息")
public class WeChatOAuthUserVO {

    private String openId;
    private String unionId;
    private String nickname;
    private String avatar;
    private Integer sex;
    private String city;
    private String province;
    private String country;
    private List<String> privilege;
}
