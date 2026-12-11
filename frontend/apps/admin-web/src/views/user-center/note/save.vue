<template>
	<el-dialog :title="titleMap[mode]" v-model="visible" :width="1000" :close-on-click-modal="false" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" :disabled="mode === 'show'" ref="form" label-width="100px">
			<el-form-item label="笔记主题" prop="title">
				<el-input v-model="form.title" placeholder="请输入笔记主题" clearable></el-input>
			</el-form-item>
			<el-form-item label="笔记内容" prop="content">
				<sc-editor v-model="form.content" style="width:100%" placeholder="请输入笔记详情" :height="300"/>
			</el-form-item>

		</el-form>
		<template #footer>
			<el-button @click="visible = false">取 消</el-button>
			<el-button v-if="mode !== 'show'" type="primary" :loading="isSaving" @click="submit()">保 存</el-button>
		</template>
	</el-dialog>
</template>

<script>
import {defineAsyncComponent} from 'vue';
import formMix from '@/mixins/formMix'

const scEditor = defineAsyncComponent(() => import('@/components/scEditor'));
export default {
	name: 'NoteForm',
	mixins: [formMix],
	components: {
		scEditor
	},
	emits: ['success', 'closed'],
	data() {
		return {
			form: {
				state: '1'
			},
			rules: {
				title: [
					{required: true, message: '请输入笔记主题'}
				],
				content: [
					{required: true, message: '请输入笔记内容'}
				]
			}
		}
	},
	methods: {
		submit() {
			this.$refs.form.validate(async (valid) => {
				if (valid) {
					this.isSaving = true;
					let data = this.$TOOL.formatFormData(['state'],this.form)
					let res = await this.$API.table.note.save.post(data)
					this.isSaving = false;
					if (!res.code) {
						this.$emit('success')
						this.visible = false;
						this.$message.success("操作成功")
					} else {
						await this.$alert(res.msg, "提示", {type: 'error'})
					}
				}
			}).catch((e) => {
				console.log(e)
			})
		},

		setData(data) {
			Object.assign(this.form, this.$TOOL.formatFormData(['state'],data,'s'))
		}
	}
}
</script>

<style>
</style>
