<template>
	<sc-dialog :title="titleMap[mode]" v-model="visible" :width="900" destroy-on-close @closed="$emit('closed')">
		<el-form :model="form" :rules="rules" ref="dialogForm" label-width="100px" label-position="right" class="product-form">
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="商品名称" prop="name">
						<el-input v-model="form.name" placeholder="请输入商品名称" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="商品编码" prop="code">
						<el-input v-model="form.code" placeholder="请输入商品编码" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="分类名称" prop="categoryId">
						<el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%;" clearable filterable>
							<el-option
								v-for="item in categoryList"
								:key="item.id"
								:label="item.name"
								:value="item.id"
							></el-option>
						</el-select>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="单位名称" prop="unitId">
						<el-select v-model="form.unitId" placeholder="请选择单位" style="width: 100%;" clearable filterable>
							<el-option
								v-for="item in unitList"
								:key="item.id"
								:label="item.name"
								:value="item.id"
							></el-option>
						</el-select>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="规格" prop="spec">
						<el-input v-model="form.spec" placeholder="请输入规格" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="型号" prop="model">
						<el-input v-model="form.model" placeholder="请输入型号" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="颜色" prop="color">
						<el-input v-model="form.color" placeholder="请输入颜色" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="重量" prop="weight">
						<el-input v-model="form.weight" placeholder="请输入重量" clearable></el-input>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="销售价格" prop="price">
						<el-input-number v-model="form.price" :min="0" :precision="2" controls-position="right" style="width: 100%;"></el-input-number>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="成本价格" prop="costPrice">
						<el-input-number v-model="form.costPrice" :min="0" :precision="2" controls-position="right" style="width: 100%;"></el-input-number>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="最小库存" prop="minStock">
						<el-input-number v-model="form.minStock" :min="0" controls-position="right" style="width: 100%;"></el-input-number>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="最大库存" prop="maxStock">
						<el-input-number v-model="form.maxStock" :min="0" controls-position="right" style="width: 100%;"></el-input-number>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="条形码" prop="barCode">
						<el-input v-model="form.barCode" placeholder="请输入条形码" clearable></el-input>
					</el-form-item>
				</el-col>
				<el-col :span="12">
					<el-form-item label="排序" prop="sort">
						<el-input-number v-model="form.sort" :min="0" controls-position="right" style="width: 100%;"></el-input-number>
					</el-form-item>
				</el-col>
			</el-row>
			<el-row :gutter="20">
				<el-col :span="12">
					<el-form-item label="状态" prop="status">
						<el-radio-group v-model="form.status">
							<el-radio :label="1">启用</el-radio>
							<el-radio :label="0">禁用</el-radio>
						</el-radio-group>
					</el-form-item>
				</el-col>
			</el-row>
			
			<el-form-item label="商品主图" prop="imageUrl">
				<sc-upload v-model="form.imageUrl" :width="120" :height="120" title="主图"></sc-upload>
				<div class="upload-tip">建议尺寸: 400x400px，支持 jpg、png 格式</div>
			</el-form-item>
			
			<el-form-item label="商品图片" prop="images">
				<div class="multi-upload">
					<div class="image-list">
						<div class="image-item" v-for="(img, index) in imageList" :key="index">
							<el-image :src="getViewUrl(img)" fit="cover" :preview-src-list="imageList.map(i => getViewUrl(i))" :initial-index="index"></el-image>
							<div class="image-actions">
								<span class="del-btn" @click="removeImage(index)"><el-icon><el-icon-delete/></el-icon></span>
							</div>
						</div>
						<el-upload
							class="image-uploader"
							action="#"
							:show-file-list="false"
							:before-upload="beforeImageUpload"
							:http-request="handleImageUpload"
							accept="image/jpeg,image/png,image/gif"
						>
							<div class="upload-placeholder">
								<el-icon><el-icon-plus/></el-icon>
								<span>添加图片</span>
							</div>
						</el-upload>
					</div>
				</div>
				<div class="upload-tip">可上传多张图片，第一张将作为商品展示主图</div>
			</el-form-item>
			
			<el-form-item label="商品简介" prop="description">
				<el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入商品简介，用于商品列表展示" clearable maxlength="200" show-word-limit></el-input>
			</el-form-item>
			
			<el-form-item label="商品详情" prop="detail">
				<sc-editor v-model="form.detail" :height="350" placeholder="请输入商品详情" style="width: 100%;"></sc-editor>
			</el-form-item>
			
			<el-form-item label="备注" prop="remark">
				<el-input v-model="form.remark" type="textarea" :rows="2" placeholder="请输入备注" clearable></el-input>
			</el-form-item>
		</el-form>
		<template #footer>
			<el-button @click="visible=false">取 消</el-button>
			<el-button type="primary" @click="submit" :loading="isSaving">保 存</el-button>
		</template>
	</sc-dialog>
</template>

<script>
import uploadConfig from "@/config/upload"
import scEditor from '@/components/scEditor'

export default {
	emits: ['success', 'closed'],
	components: {
		scEditor
	},
	data() {
		return {
			mode: "add",
			titleMap: {
				add: '新增商品',
				edit: '编辑商品'
			},
			visible: false,
			isSaving: false,
			categoryList: [],
			unitList: [],
			form: {
				id: null,
				name: '',
				code: '',
				categoryId: null,
				unitId: null,
				spec: '',
				model: '',
				color: '',
				weight: '',
				price: 0,
				costPrice: 0,
				minStock: 0,
				maxStock: 0,
				barCode: '',
				status: 1,
				sort: 0,
				remark: '',
				imageUrl: '',
				images: '',
				description: '',
				detail: ''
			},
			rules: {
				name: [
					{required: true, message: '请输入商品名称', trigger: 'blur'}
				]
			}
		}
	},
	computed: {
		imageList() {
			if (this.form.images) {
				return this.form.images.split(',').filter(img => img.trim())
			}
			return []
		}
	},
	async mounted() {
		await this.loadCategoryList()
		await this.loadUnitList()
	},
	methods: {
		getViewUrl(url) {
			return this.$TOOL.file.viewFile(url)
		},
		async loadCategoryList() {
			const res = await this.$API.wms.category.list.get()
			this.categoryList = res.data || []
		},
		async loadUnitList() {
			const res = await this.$API.wms.unit.list.get()
			this.unitList = res.data || []
		},
		open(mode='add'){
			this.mode = mode;
			this.visible = true;
			if (mode === 'add') {
				this.form = {
					id: null,
					name: '',
					code: '',
					categoryId: null,
					unitId: null,
					spec: '',
					model: '',
					color: '',
					weight: '',
					price: 0,
					costPrice: 0,
					minStock: 0,
					maxStock: 0,
					barCode: '',
					status: 1,
					sort: 0,
					remark: '',
					imageUrl: '',
					images: '',
					description: '',
					detail: ''
				}
			}
			return this;
		},
		submit(){
			this.$refs.dialogForm.validate(async (valid) => {
				if (valid) {
					this.isSaving = true;
					try {
						if (this.mode === 'add') {
							await this.$API.wms.product.save.post(this.form);
						} else {
							await this.$API.wms.product.update.post(this.form);
						}
						this.$emit('success', this.form, this.mode)
						this.visible = false;
						this.$message.success("操作成功")
					} catch (error) {
						this.$message.error("保存失败: " + (error.message || '未知错误'));
					} finally {
						this.isSaving = false;
					}
				}
			})
		},
		async setData(id){
			const res = await this.$API.wms.product.detail.get(id);
			const data = res.data;
			this.form.id = data.id
			this.form.name = data.name
			this.form.code = data.code
			this.form.categoryId = data.categoryId
			this.form.unitId = data.unitId
			this.form.spec = data.spec
			this.form.model = data.model
			this.form.color = data.color
			this.form.weight = data.weight
			this.form.price = data.price
			this.form.costPrice = data.costPrice
			this.form.minStock = data.minStock
			this.form.maxStock = data.maxStock
			this.form.barCode = data.barCode
			this.form.status = data.status
			this.form.sort = data.sort || 0
			this.form.remark = data.remark
			this.form.imageUrl = data.imageUrl
			this.form.images = data.images || ''
			this.form.description = data.description || ''
			this.form.detail = data.detail || ''
		},
		beforeImageUpload(file) {
			const isImage = ['image/jpeg', 'image/png', 'image/gif'].includes(file.type)
			if (!isImage) {
				this.$message.error('只能上传图片文件!')
				return false
			}
			const isLt5M = file.size / 1024 / 1024 < 5
			if (!isLt5M) {
				this.$message.error('图片大小不能超过 5MB!')
				return false
			}
			return true
		},
		async handleImageUpload(options) {
			const formData = new FormData()
			formData.append(uploadConfig.filename, options.file)
			try {
				const res = await uploadConfig.apiObj.post(formData)
				const result = uploadConfig.parseData(res)
				if (result.code === uploadConfig.successCode) {
					const currentImages = this.form.images ? this.form.images.split(',').filter(img => img.trim()) : []
					currentImages.push(result.formValue)
					this.form.images = currentImages.join(',')
				} else {
					this.$message.error(result.msg || '上传失败')
				}
			} catch (e) {
				this.$message.error('上传失败')
			}
		},
		removeImage(index) {
			const currentImages = this.form.images.split(',').filter(img => img.trim())
			currentImages.splice(index, 1)
			this.form.images = currentImages.join(',')
		}
	}
}
</script>

<style scoped>
.product-form {
	max-height: 65vh;
	overflow-y: auto;
}

.upload-tip {
	font-size: 12px;
	color: #909399;
	margin-top: 8px;
}

.multi-upload {
	width: 100%;
}

.image-list {
	display: flex;
	flex-wrap: wrap;
	gap: 10px;
}

.image-item {
	width: 100px;
	height: 100px;
	border-radius: 6px;
	overflow: hidden;
	position: relative;
	border: 1px solid #dcdfe6;
}

.image-item .el-image {
	width: 100%;
	height: 100%;
}

.image-actions {
	position: absolute;
	top: 0;
	right: 0;
	display: none;
}

.image-actions .del-btn {
	display: flex;
	justify-content: center;
	align-items: center;
	width: 24px;
	height: 24px;
	background: #f56c6c;
	color: #fff;
	cursor: pointer;
	border-radius: 0 0 0 6px;
}

.image-item:hover .image-actions {
	display: block;
}

.image-uploader {
	width: 100px;
	height: 100px;
}

.image-uploader :deep(.el-upload) {
	width: 100%;
	height: 100%;
}

.upload-placeholder {
	width: 100px;
	height: 100px;
	border: 1px dashed #d9d9d9;
	border-radius: 6px;
	display: flex;
	flex-direction: column;
	justify-content: center;
	align-items: center;
	cursor: pointer;
	transition: border-color 0.2s;
}

.upload-placeholder:hover {
	border-color: #409eff;
}

.upload-placeholder .el-icon {
	font-size: 20px;
	color: #8c939d;
}

.upload-placeholder span {
	font-size: 12px;
	color: #8c939d;
	margin-top: 4px;
}
</style>

<style>
.el-dialog.is-fullscreen .product-form {
	max-height: calc(100vh - 160px);
}
</style>
