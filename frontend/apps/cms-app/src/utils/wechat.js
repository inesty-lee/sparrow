/**
 * @description JS-SDK
 * @document https://developers.weixin.qq.com/doc/offiaccount/OA_Web_Apps/JS-SDK.html
 */
import jWeixin from 'weixin-js-sdk'

export default {
    // 权限验证配置
    wechatConfig(data) {
        jWeixin.config({
            // 是否开启调试模式
            debug: false,
            // 公众号的唯一标识
            appId: data.appId,
            // 生成签名的时间戳
            timestamp: data.timestamp,
            // 生成签名的随机串
            nonceStr: data.nonceStr,
            // 签名
            signature: data.signature,
            // 需要使用的JS接口列表
            jsApiList: ['updateAppMessageShareData', 'updateTimelineShareData', 'scanQRCode']
        })
        // 验证成功
        jWeixin.ready(function(res) {
            data.success && data.success(res);
        })
        // 验证失败
        jWeixin.error(function(error) {
            data.fail && data.fail(error);
        });
    },
    // 分享给微信好友
    shareWechat(data) {
        jWeixin.updateAppMessageShareData({
            // 分享标题
            title: data.title,
            // 分享描述
            desc: data.desc,
            // 分享链接
            link: data.link,
            // 分享图标
            imgUrl: data.imgUrl,
            // 设置成功
            success: function(res) {
                data.success && data.success(res)
            },
            // 设置失败
            fail: function(error) {
                data.fail && data.fail(error)
            }
        })
    },
    // 分享到微信朋友圈
    shareWechatMoments(data) {
        jWeixin.updateTimelineShareData({
            // 分享标题
            title: data.title,
            // 分享链接
            link: data.link,
            // 分享图标
            imgUrl: data.imgUrl,
            // 设置成功
            success: function(res) {
                data.success && data.success(res)
            },
            // 设置失败
            fail: function(error) {
                data.fail && data.fail(error)
            }
        })
    },
    // 微信扫码
    wechatScan(data) {
        jWeixin.scanQRCode({
            // 默认为0，扫描结果由微信处理，1则直接返回扫描结果
            needResult: 1,
            // 可以指定扫二维码还是一维码，默认二者都有
            scanType: ['qrCode', 'barCode'],
            // 扫码成功
            success: function(res) {
                data.success && data.success(res)
            },
            // 扫码失败
            fail: function(error) {
                data.fail && data.fail(error)
            }
        })
    }
}