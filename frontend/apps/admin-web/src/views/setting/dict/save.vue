<template>
	<el-dialog
		v-model="visible"
		:title="mode === 'add' ? '添加字典' : '编辑字典'"
		width="800px"
		:close-on-click-modal="false"
		@closed="handleClosed"
	>
		<el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
			<el-form-item label="上级分类" prop="parentId">
				<el-cascader
					v-model="form.parentId"
					:options="dictTree"
					:props="{ value: 'id', label: 'dictName', checkStrictly: true, emitPath: false }"
					placeholder="请选择上级分类"
					clearable
					style="width: 100%"
				/>
			</el-form-item>

			<el-form-item label="分类名称" prop="categoryName">
				<el-input v-model="form.categoryName" placeholder="请输入分类名称" clearable />
			</el-form-item>

			<el-form-item label="分类编码" prop="categoryCode">
				<el-input v-model="form.categoryCode" placeholder="请输入分类编码" clearable />
			</el-form-item>

			<el-form-item label="字典标签" prop="dictLabel">
				<el-input v-model="form.dictLabel" placeholder="请输入字典标签" clearable />
			</el-form-item>

			<el-form-item label="字典值" prop="dictValue">
				<el-input v-model="form.dictValue" placeholder="请输入字典值" clearable />
			</el-form-item>

			<el-form-item label="显示排序" prop="sort">
				<el-input-number v-model="form.sort" :min="0" :max="999" />
			</el-form-item>

			<el-form-item label="状态" prop="status">
				<el-radio-group v-model="form.status">
					<el-radio :label="1">启用</el-radio>
					<el-radio :label="0">禁用</el-radio>
				</el-radio-group>
			</el-form-item>

			<el-form-item label="备注" prop="remark">
				<el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" />
			</el-form-item>
		</el-form>

		<template #footer>
			<el-button @click="visible = false">取消</el-button>
			<el-button type="primary" @click="handleSubmit" :loading="isSaving">确定</el-button>
		</template>
	</el-dialog>
</template>

<script>
import formMix from '@/mixins/formMix'

export default {
	name: 'DictSave',
	mixins: [formMix],
	emits: ['success', 'closed'],
	data() {
		return {
			dictTree: [],
			form: {
				id: null,
				parentId: 0,
				categoryName: '',
				categoryCode: '',
				dictLabel: '',
				dictValue: '',
				sort: 0,
				status: 1,
				remark: ''
			},
			rules: {
				dictName: [
					{ required: true, message: '请输入字典名称', trigger: 'blur' }
				],
				dictCode: [
					{ required: true, message: '请输入字典编码', trigger: 'blur' }
				],
				dictType: [
					{ required: true, message: '请输入字典类型', trigger: 'blur' }
				]
			}
		}
	},
	methods: {
		open(mode = 'add') {
			this.mode = mode
			this.visible = true
			this.loadDictTree()
			if (mode === 'add') {
				this.resetForm()
			}
			return this
		},

		async loadDictTree() {
			try {
				const res = await this.$API.system.dict.dict.tree.get()
				// tree接口返回分页格式，数据在 res.data.records 中
				this.dictTree = [{ id: 0, dictName: '顶级分类', children: res.data.records || [] }]
			} catch (e) {
				this.dictTree = [{ id: 0, dictName: '顶级分类' }]
			}
		},

		setData(data) {
			this.$nextTick(() => {
				Object.assign(this.form, {
					id: data.id,
					parentId: data.parentId || 0,
					categoryName: data.categoryName,
					categoryCode: data.categoryCode,
					dictLabel: data.dictLabel,
					dictValue: data.dictValue,
					sort: data.sort,
					status: data.status,
					remark: data.remark
				})
			})
			return this
		},

		resetForm() {
			this.form = {
				id: null,
				parentId: 0,
				categoryName: '',
				categoryCode: '',
				dictLabel: '',
				dictValue: '',
				sort: 0,
				status: 1,
				remark: ''
			}
			this.$nextTick(() => {
				this.$refs.formRef?.clearValidate()
			})
		},

		handleSubmit() {
			this.$refs.formRef.validate(async (valid) => {
				if (valid) {
					this.isSaving = true
					try {
						if (this.mode === 'add') {
							await this.$API.system.dict.save.post(this.form)
						} else {
							await this.$API.system.dict.update.post(this.form)
						}
						this.$message.success(this.mode === 'add' ? '添加成功' : '更新成功')
						this.visible = false
						this.$emit('success', this.form, this.mode)
					} catch (error) {
						// 错误已在拦截器处理
					} finally {
						this.isSaving = false
					}
				}
			})
		},

		handleClosed() {
			this.resetForm()
			this.$emit('closed')
		}
	}
}
</script>
