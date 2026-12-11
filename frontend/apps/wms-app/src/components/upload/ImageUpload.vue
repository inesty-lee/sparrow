<template>
  <view class="custom-upload">
    <uni-file-picker :value="fileList" :limit="limit" :file-extname="fileType" :auto-upload="false"
                     @select="selectFile" @delete="deleteFile"></uni-file-picker>
    <view class="text-muted" v-if="isShowTip">
      {{ fileType.join("、") }}格式，文件不超过{{ fileSize }}MB
    </view>
  </view>
</template>

<script>
import tool from "@/utils/tool";

export default {
  props: {
    // 父级的v-model值
    modelValue: {
      type: [String, Array],
      default: ''
    },
    // 数量限制
    limit: {
      type: Number,
      default: 1
    },
    // 大小限制(MB)
    fileSize: {
      type: Number,
      default: 4
    },
    // 文件类型
    fileType: {
      type: Array,
      default: () => ['jpg', 'jpeg', 'png', 'gif']
    },
    // 文件标识
    bucketName: {
      type: String,
      default: 'userPic'
    },
    // 是否显示提示
    isShowTip: {
      type: Boolean,
      default: true
    }
  },
  data() {
    return {
      number: 0,
      fileList: []
    }
  },
  watch: {
    // 监听父级的v-model值
    modelValue: {
      handler(val) {
        if (val) {
          // 首先将值转为数组
          const list = Array.isArray(val) ? val : val.split(',');
          // 然后将数组转为对象数组
          this.fileList = list.map(item => {
            if (typeof item === "string") {
              let itemArr = item.split('/');
              let fullName = item.split('.');
              console.log('item==',item)
              let newItem = {
                fileName: item,
                name: itemArr[itemArr.length - 1],
                url: import.meta.env.VITE_APP_IMAGE_URL + '?key=' + tool.crypto.MD5(item + 'crep-view-file-key') + '&fileName=' + item,
                extname: fullName[fullName.length - 1]
              }
              item = newItem
            }
            return item;
          });
        } else {
          this.fileList = [];
        }
      },
      immediate: true
    }
  },
  methods: {
    // 选择文件
    selectFile(e) {
      let file = e.tempFiles[0];
      // 校检文件类型
      if (this.fileType) {
        const fileExt = file.extname;
        const isTypeOk = this.fileType.indexOf(fileExt) >= 0;
        if (!isTypeOk) {
          uni.showToast({
            icon: 'none',
            title: '文件格式不正确'
          })
          return false;
        }
      }
      // 校检文件大小
      if (this.fileSize) {
        const isLt = file.size / 1024 / 1024 < this.fileSize;
        if (!isLt) {
          uni.showToast({
            icon: 'none',
            title: '文件大小不能超过' + this.fileSize + 'MB'
          })
          return false;
        }
      }
      // 上传文件
      this.uploadFile({
        file: e.tempFilePaths[0]
      })
    },
    // 上传文件
    async uploadFile(params) {
      let {
        code,
        data,
        msg
      } = await this.$API.common.upload.upload({
        bucketName: this.bucketName
      }, {
        filePath: params.file
      });
      if (data && data.fileName) {
        let itemArr = data.fileName.split('/');
        let fullName = data.fileName.split('.');
        let newFile = {
          fileName: data.fileName,
          name: itemArr[itemArr.length - 1],
          url: import.meta.env.VITE_APP_IMAGE_URL + '?key=' + tool.crypto.MD5(data.fileName + 'crep-view-file-key') + '&fileName=' + data.fileName,
          extname: fullName[fullName.length - 1]
        }
        let newFileList = [];
        if (this.limit > 1) {
          newFileList = this.$TOOL.objCopy(this.fileList);
        }
        newFileList.push(newFile);
        console.log(newFileList)
        this.$emit("update:modelValue", this.listToString(newFileList));
      } else {
        uni.showToast({
          icon: 'none',
          title: msg
        });
      }
    },
    // 删除文件
    deleteFile(e) {
      let newFileList = this.$TOOL.objCopy(this.fileList);
      newFileList.splice(e.index, 1);
      this.$emit("update:modelValue", this.listToString(newFileList));
    },
    // 对象转成指定字符串分隔
    listToString(list, separator) {
      let array = [];
      separator = separator || ",";
      for (let i in list) {
        if (list[i].fileName) {
          array.push(list[i].fileName)
        }
      }
      console.log(array)
      if (this.limit > 1) {
        return array;
      } else {
        return array.join(separator);
      }
    }
  }
};
</script>

<style scoped lang="scss">

</style>