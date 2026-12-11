package org.clean.system.wechat.controller;

import lombok.RequiredArgsConstructor;
import org.clean.common.core.R;
import org.clean.system.wechat.service.WeChatJsSdkService;
import org.clean.system.wechat.vo.WeChatJsSdkConfigVO;
import org.clean.system.wechat.vo.WeChatOAuthUserVO;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wechat")
@RequiredArgsConstructor
public class WeChatJsSdkController {

    private final WeChatJsSdkService jsSdkService;

    @GetMapping("jsSdk/config")
    public R<WeChatJsSdkConfigVO> config(@RequestParam Long accountId, @RequestParam String url) {
        return R.ok(jsSdkService.getConfig(accountId, url));
    }

    @GetMapping("oauth/url")
    public R<String> oauthUrl(@RequestParam Long accountId,
                              @RequestParam String redirectUri,
                              @RequestParam(required = false) String scope) {
        return R.ok(jsSdkService.buildOAuthUrl(accountId, redirectUri, scope));
    }

    @GetMapping("oauth/user")
    public R<WeChatOAuthUserVO> oauthUser(@RequestParam Long accountId, @RequestParam String code) {
        return R.ok(jsSdkService.getOAuthUser(accountId, code));
    }
}
