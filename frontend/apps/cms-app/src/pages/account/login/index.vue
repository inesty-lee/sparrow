<template>
  <view class="height-fill">
    <view class="wave-box wave-animation">
      <view class="wave-box-item">
        <view class="wave wave-top">
          <uv-image :src="$FILTER.staticFilter('images/wave_top.png')" mode="widthFix" width="100%"
                    height="auto"></uv-image>
        </view>
      </view>
      <view class="wave-box-item">
        <view class="wave wave-middle">
          <uv-image :src="$FILTER.staticFilter('images/wave_mid.png')" mode="widthFix" width="100%"
                    height="auto"></uv-image>
        </view>
      </view>
      <view class="wave-box-item">
        <view class="wave wave-bottom">
          <uv-image :src="$FILTER.staticFilter('images/wave_bot.png')" mode="widthFix" width="100%"
                    height="auto"></uv-image>
        </view>
      </view>
    </view>
    <view class="column-layout justify-content-center text-white">
      <view class="position-relative" style="z-index: 9;">
        <view class="text-center">
          <view class="d-flex justify-content-center">
            <uv-image :src="logo" width="64px" height="64px" radius="32px"></uv-image>
          </view>
          <view class="mt-3">
            <text class="fz-xlg">账号登录</text>
          </view>
        </view>
        <view class="p-5">
          <AccountLogin @success="loginSuccess" />
        </view>
      </view>
    </view>
    <uv-loading-page :loading="loading" loading-text="登录中..." font-size="24rpx"></uv-loading-page>
  </view>
</template>

<script>
import {setToken} from '@/utils/auth'
import AccountLogin from './components/AccountLogin.vue'

export default {
  components: {
    AccountLogin
  },
  data() {
    return {
      loading: false,
      logo: import.meta.env.VITE_APP_LOGO_URL ? import.meta.env.VITE_APP_LOGO_URL : this.$FILTER.staticFilter(
          'images/logo.svg'),
      nextPath: ''
    }
  },
  onLoad(options) {
    this.nextPath = options.path ? decodeURIComponent(options.path) : '/pages/index/index';
  },
  methods: {
    async loginSuccess(tokenData) {
      this.loading = true;
      try {
        setToken(tokenData.token)
        
        let res = await this.$API.login.userInfo.get();
        if (res.code === 200) {
          const userContext = res.data;
          const userInfo = {
            userId: userContext.userId,
            username: userContext.username,
            nickname: userContext.nickname,
            phone: userContext.phone,
            email: userContext.email,
            avatar: userContext.avatar,
            deptId: userContext.deptId
          }
          this.$TOOL.data.set("USER_INFO", userInfo)
          
          if (userContext.permissions) {
            this.$TOOL.data.set("PERMISSIONS", userContext.permissions)
          }
          if (userContext.menuList && userContext.menuList.length > 0) {
            this.$TOOL.data.set("MENU", userContext.menuList)
          }
          
          uni.showToast({
            icon: 'success',
            title: '登录成功'
          });
          
          setTimeout(() => {
            uni.$uv.route({
              url: this.nextPath,
              type: 'reLaunch'
            });
          }, 500);
        } else {
          uni.showToast({
            icon: 'none',
            title: res.msg || '获取用户信息失败'
          });
        }
      } catch (error) {
        console.error('获取用户信息失败:', error);
        uni.showToast({
          icon: 'none',
          title: '获取用户信息失败'
        });
      } finally {
        this.loading = false;
      }
    }
  }
}
</script>

<style scoped lang="scss">
.wave-box {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  overflow: hidden;
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  top: 0;
  margin: auto;

  .wave-box-item {
    position: absolute;
    width: 100%;
    height: 100%;
    overflow: hidden;

    .wave {
      position: absolute;
      left: 0;
      bottom: 0;
      width: 200%;
    }

    .wave-top {
      z-index: 3;
      opacity: 0.4;
    }

    .wave-middle {
      z-index: 2;
      opacity: 0.6;
    }

    .wave-bottom {
      z-index: 1;
      opacity: 0.8;
    }
  }
}

.wave-animation {
  .wave-top {
    animation: moveWave 20s linear infinite;
  }

  .wave-middle {
    animation: moveWave 10s linear infinite;
  }

  .wave-bottom {
    animation: moveWave 15s linear infinite;
  }
}

@keyframes moveWave {
  0% {
    transform: translateX(0) translateZ(0) scaleY(1)
  }

  50% {
    transform: translateX(-50%) translateZ(0) scaleY(1.5)
  }

  100% {
    transform: translateX(0) translateZ(0) scaleY(1)
  }
}
</style>
