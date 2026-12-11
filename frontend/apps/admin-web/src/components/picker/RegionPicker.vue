<template>
	<div class="flex-fill">
		<div @click="open">
			<slot>
				<el-input v-model="inputValue" :placeholder="placeholder" readonly />
			</slot>
		</div>
		<el-dialog v-model="dialogVisible" :close-on-click-modal="false" :width="1000" append-to-body>
			<template #header>
				<span class="fz-lg">选择地区</span>
				<span class="text-muted" v-if="maxChecked > 1">（最多可选{{maxChecked}}项）</span>
			</template>
			<div class="picker-row">
				<div class="picker-row-item">
					<div class="picker-list">
						<div class="picker-list-item text-muted">省份</div>
						<div class="picker-list-item" :id="'first'+item.id" :class="{'active':item.id==firstSelected}"
							v-for="(item,index) in firstArray" :key="index" @click="handlePicker(item,'first')">
							{{item.name}}
						</div>
					</div>
				</div>
				<div class="picker-row-item">
					<div class="picker-list">
						<div class="picker-list-item text-muted">城市</div>
						<div class="picker-list-item" :id="'second'+item.id" :class="{'active':item.id==secondSelected}"
							v-for="(item,index) in secondArray" :key="index" @click="handlePicker(item,'second')">
							{{item.name}}
						</div>
					</div>
				</div>
				<div class="picker-row-item">
					<div class="picker-list">
						<div class="picker-list-item text-muted">区县</div>
						<div class="picker-list-item" :id="'third'+item.id" :class="{'active':item.id==thirdSelected}"
							v-for="(item,index) in thirdArray" :key="index" @click="handlePicker(item,'third')">
							{{item.name}}
						</div>
					</div>
				</div>
			</div>
			<template #footer>
				<div class="d-flex text-left">
					<div class="flex-fill" style="min-height: 60px;">
						<div>当前选择：</div>
						<div class="d-flex align-items-center flex-wrap">
							<div class="flex-shrink-0 pt-2 pr-2" v-for="(item,index) in labels" :key="item">
								<el-tag closable @close="tagClose(index)">{{item}}</el-tag>
							</div>
						</div>
					</div>
					<div class="flex-shrink-0 pl-4">
						<el-button v-if="unlimited" @click="handleUnlimited">不限</el-button>
						<el-button type="primary" @click="handleSubmit">确定</el-button>
					</div>
				</div>
			</template>
		</el-dialog>
	</div>
</template>

<script>
import region from './data/region.js'

export default {
		name: 'RegionPicker',
		props: {
			placeholder: {
				type: String,
				default: '请选择地区'
			},
			// 父级的v-model值
			modelValue: {
				type: Array,
				default () {
					return []
				}
			},
			// 数据源
			dataSource: {
				type: Object,
				default () {
					return null
				}
			},
			// 设置当前显示
			currentDisplay: {
				type: Array,
				default () {
					return [20, 407]
				}
			},
			// 最大可选数量，范围1~5
			maxChecked: {
				type: Number,
				default: 1,
			},
			// 是否有不限按钮
			unlimited: {
				type: Boolean,
				default: false,
			}
		},
		data() {
			return {
				dialogVisible: false,
				inputValue: '',
				// 数据源
				options: {
					0: []
				},
				firstArray: [],
				secondArray: [],
				thirdArray: [],
				// 预选值
				firstSelected: '',
				secondSelected: '',
				thirdSelected: '',
				// 已选id数组
				selected: [],
				// 已选name数组
				labels: []
			}
		},
		watch: {
			// 监听父级的v-model值
			modelValue: {
				handler(val) {
					let selected = [];
					let labels = [];
					let inputValue = '';
					if (val && val.length > 0) {
						if (this.maxChecked > 1) {
							val.forEach((item) => {
								labels.push(this.getName(item))
							})
						} else {
							labels.push(this.getName(val))
						}
						selected = this.$TOOL.objCopy(val)
						inputValue = labels.join(',')
					} else {
						inputValue = this.unlimited ? '不限' : ''
					}
					this.selected = selected
					this.labels = labels
					this.inputValue = inputValue
				},
				immediate: true
			}
		},
		mounted() {
			this.options = this.dataSource ? this.dataSource : region;
			this.init(this.currentDisplay);
		},
		methods: {
			open() {
				// 打开弹窗
				this.dialogVisible = true
			},
			// 初始化
			init(display) {
				this.firstArray = this.options[0];
				if (display.length == 0) {
					let firstId = this.options[0][0].id;
					display.push(firstId)
					display.push(this.options[firstId][0].id)
				}
				display.forEach((item, index) => {
					let all = [{
						name: '全部区域',
						id: item
					}]
					switch (index) {
						case 0:
							this.firstSelected = item;
							this.secondArray = this.options[item]
							break
						case 1:
							this.secondSelected = item;
							this.thirdArray = all.concat(this.options[item] ? this.options[item] : [])
							break
					}
				})
			},
			// 获取数据name值
			getName(selected) {
				let options = this.dataSource ? this.dataSource : region;
				let labels = [];
				selected.forEach((item, index) => {
					let keyName = index > 0 ? selected[index - 1] : 0;
					options[keyName].forEach((item2) => {
						if (item2.id == item) {
							labels.push(item2.name)
						}
					})
				})
				return labels.join('-')
			},
			// 选择
			handlePicker(item, type) {
				if (type == 'first') {
					let firstId = item.id;
					if (!this.options[firstId]) {
						return false
					}
					let secondId = this.options[firstId][0].id;
					let all = [{
						name: '全部区域',
						id: secondId
					}]
					this.secondArray = this.options[firstId]
					this.thirdArray = all.concat(this.options[secondId] ? this.options[secondId] : [])
					this.firstSelected = firstId;
					this.secondSelected = secondId;
					this.thirdSelected = ''
				} else if (type == 'second') {
					let secondId = item.id;
					let all = [{
						name: '全部区域',
						id: secondId
					}]
					this.thirdArray = all.concat(this.options[secondId] ? this.options[secondId] : [])
					this.secondSelected = secondId;
					this.thirdSelected = ''
				} else if (type == 'third') {
					let selected = [];
					let labels = [];
					let thirdId = item.id;
					this.thirdSelected = thirdId
					selected.push(this.firstSelected)
					selected.push(this.secondSelected)
					if (item.name != '全部区域') {
						selected.push(this.thirdSelected)
					}
					labels.push(this.getName(selected))
					if (this.maxChecked > 1) {
						if (this.labels.includes(labels[0])) {
							return false
						} else {
							this.selected.push(selected);
							this.labels.push(labels[0]);
						}
					} else {
						this.selected = selected;
						this.labels = labels;
						this.handleSubmit();
					}
				}
			},
			// 删除已选
			tagClose(index) {
				if (this.maxChecked > 1) {
					this.selected.splice(index, 1)
					this.labels.splice(index, 1)
				} else {
					this.selected = []
					this.labels = []
				}
			},
			// 不限按钮
			handleUnlimited() {
				this.selected = []
				this.labels = []
				this.handleSubmit()
			},
			// 确定按钮
			handleSubmit() {
				if (this.labels.length > this.maxChecked) {
					this.$message({
						type: 'error',
						message: '最多可选' + this.maxChecked + '项'
					});
				} else {
					this.$emit("update:modelValue", this.selected)
					this.$emit("change", {
						selected: this.selected,
						labels: this.labels
					})
					// 关闭弹窗
					this.dialogVisible = false
				}
			}
		}
	}
</script>

<style lang="scss" scoped>
	.picker-row {
		display: flex;
		flex-direction: row;
		background-color: var(--el-bg-color-page);
		height: 400px;
	}

	.picker-row-item {
		width: 33.33%;
		flex: 1 1 auto;
		min-width: 0;
		min-height: 0;
		height: 100%;
		box-shadow: 1px 0 0 rgba(255, 255, 255, 1);
	}

	.picker-list {
		height: 100%;
		overflow-y: scroll;
	}

	.picker-list-item {
		padding-left: 20px;
		padding-top: 8px;
		padding-bottom: 8px;
		cursor: pointer;

		&.active {
			background-color: var(--el-color-primary);
			color: #fff;
		}
	}
</style>
