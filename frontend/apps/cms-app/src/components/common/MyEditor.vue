<template>
	<view class="editor-wrapper">
		<editor id="editor" class="ql-container" placeholder="请输入..." @blur="blur" @statuschange="onStatusChange"
			:read-only="readOnly" @ready="onEditorReady">
		</editor>
	</view>
</template>

<script>
	export default {
		name:'MyEditor',
		props: ['modelValue'],
		emits: ['update:modelValue'],
		data() {
			return {
				readOnly: false,
				formats: {},
			}
		},
		watch:{
		   modelValue(n,o){
			  if(n) this.onEditorReady()
		   }	
		},
		methods: {
			onEditorReady() {
				uni.createSelectorQuery().select('#editor').context((res) => {
					this.editorCtx = res.context
					if (!res) return
					res.context.setContents({
						html: this.modelValue
					})
				}).exec()
			},

			blur() {
				this.editorCtx.getContents({
					success: res => {
						this.content = res.html
						this.$emit("update:modelValue", this.content)
					},
					fail: res => {
						console.log(res, 'res')
					}
				})
			},

			onStatusChange(e) {
				const formats = e.detail
				this.formats = formats
			}
		}
	}
</script>

<style lang="scss" scoped>
	.editor-wrapper {
		border: 1px solid #f1f1f1;
		padding: 5px;
		width: 650rpx;
		margin-top: 10px;	
		.ql-container {
			width: 100%;
		}
	}
</style>