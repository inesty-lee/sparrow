package org.clean.system.wechat.controller;

import lombok.RequiredArgsConstructor;
import org.clean.system.wechat.service.WeChatCallbackService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/wechat/callback")
@RequiredArgsConstructor
public class WeChatCallbackController {

    private final WeChatCallbackService callbackService;

    @GetMapping("/{accountId}")
    public String verify(@PathVariable Long accountId,
                         @RequestParam String signature,
                         @RequestParam String timestamp,
                         @RequestParam String nonce,
                         @RequestParam String echostr) {
        String result = callbackService.verify(accountId, signature, timestamp, nonce, echostr);
        return result == null ? "invalid signature" : result;
    }

    @PostMapping(value = "/{accountId}", produces = "application/xml;charset=UTF-8")
    public String receive(@PathVariable Long accountId,
                          @RequestParam(required = false) String signature,
                          @RequestParam String timestamp,
                          @RequestParam String nonce,
                          @RequestParam(required = false) String encrypt_type,
                          @RequestParam(required = false) String msg_signature,
                          @RequestBody String xml) {
        return callbackService.handle(accountId, xml, signature, timestamp, nonce, encrypt_type, msg_signature);
    }
}
