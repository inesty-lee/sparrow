<template>
	<div class="sceditor">
		<Editor v-model="contentValue" :init="init" :disabled="disabled" :placeholder="placeholder" @onClick="onClick" />
	</div>
</template>

<script>
import uploadConfig from "@/config/upload";
import Editor from '@tinymce/tinymce-vue'
import tinymce from 'tinymce/tinymce'
import 'tinymce/themes/silver'
import 'tinymce/icons/default'
import 'tinymce/models/dom'
// 引入编辑器插件
import 'tinymce/plugins/code' //编辑源码
import 'tinymce/plugins/image' //插入编辑图片
import 'tinymce/plugins/media' //插入视频
import 'tinymce/plugins/link' //超链接
import 'tinymce/plugins/preview' //预览
import 'tinymce/plugins/template' //模板
import 'tinymce/plugins/table' //表格
import 'tinymce/plugins/pagebreak' //分页
import 'tinymce/plugins/lists' //列
import 'tinymce/plugins/advlist' //列
import 'tinymce/plugins/quickbars' //快速工具条

export default {
		components: {
			Editor
		},
		props: {
			modelValue: {
				type: String,
				default: ""
			},
			placeholder: {
				type: String,
				default: ""
			},
			height: {
				type: Number,
				default: 300,
			},
			disabled: {
				type: Boolean,
				default: false
			},
			plugins: {
				type: [String, Array],
				default: 'code image media link preview table quickbars template pagebreak lists advlist'
			},
			toolbar: {
				type: [String, Array],
				default: 'undo redo | forecolor backcolor bold italic underline strikethrough link alignleft aligncenter alignright alignjustify image media table  preview code selectall | blocks fontfamily fontsize | outdent indent | numlist bullist | pagebreak'
			},
			templates: {
				type: Array,
				default: () => []
			},
			uploadHandler: {
				type: Function,
				default: null
			}
		},
		data() {
			return {
				init: {
					language_url: 'tinymce/langs/zh_CN.js',
					language: 'zh_CN',
					skin_url: 'tinymce/skins/ui/oxide',
					content_css: "tinymce/skins/content/default/content.css",
					menubar: false,
					statusbar: true,
					plugins: this.plugins,
					toolbar: this.toolbar + ' | attachment',
					font_size_formats: '12px 14px 16px 18px 22px 24px 36px 72px',
					height: this.height,
					placeholder: this.placeholder,
					branding: false,
					resize: true,
					elementpath: true,
					content_style: "",
					templates: this.templates,
					quickbars_selection_toolbar: 'forecolor backcolor bold italic underline strikethrough link',
					quickbars_image_toolbar: 'alignleft aligncenter alignright',
					quickbars_insert_toolbar: false,
					image_caption: true,
					image_advtab: true,
					images_upload_handler: (blobInfo) => {
						if (this.uploadHandler) {
							return this.uploadHandler(blobInfo)
						}
						return new Promise((resolve, reject) => {
							const data = new FormData();
							data.append(uploadConfig.filename, blobInfo.blob(), blobInfo.filename());
							uploadConfig.apiObj.post(data).then((res) => {
								const result = uploadConfig.parseData(res);
								resolve(result.src)
							}).catch(() => {
								reject("Image upload failed")
							})
						})
					},
					setup: function(editor) {
						editor.on('init', function() {
							this.getBody().style.fontSize = '14px';
						})

						// 添加附件上传按钮
						editor.ui.registry.addButton('attachment', {
							icon: 'upload',
							tooltip: '上传附件',
							onAction: function() {
								// 创建文件选择器
								const input = document.createElement('input');
								input.type = 'file';
								input.accept = '.doc,.docx,.xls,.xlsx,.ppt,.pptx,.pdf,.zip,.rar,.txt';
								input.onchange = function(e) {
									const file = e.target.files[0];
									if (!file) return;

									// 上传文件
									const formData = new FormData();
									formData.append(uploadConfig.filename, file);

									uploadConfig.apiObj.post(formData).then((res) => {
										const result = uploadConfig.parseData(res);
										// 插入附件链接
										const link = `<p><a href="${result.src}" target="_blank" download="${result.fileName}">📎 ${result.fileName}</a></p>`;
										editor.insertContent(link);
									}).catch(() => {
										alert('附件上传失败');
									});
								};
								input.click();
							}
						});
					}
				},
				contentValue: this.modelValue
			}
		},
		watch: {
			modelValue(val) {
				this.contentValue = val
			},
			contentValue(val){
				this.$emit('update:modelValue', val);
			}
		},
		mounted() {
			tinymce.init({})
		},
		methods: {
			onClick(e){
				this.$emit('onClick', e, tinymce)
			}
		}
	}
</script>

<style>
</style>
