<template>
    <el-container>
        <el-header>
            <div class="left-panel">
                <el-button v-auth="'system:storage:save'" type="primary" icon="el-icon-plus" @click="handleAdd">新增配置</el-button>
                <el-button icon="el-icon-refresh" @click="loadData">刷新</el-button>
            </div>
        </el-header>
        <el-main class="nopadding">
            <el-table :data="tableData" v-loading="loading" stripe>
                <el-table-column prop="configName" label="配置名称" min-width="150">
                    <template #default="{ row }">
                        <span>{{ row.configName }}</span>
                        <el-tag v-if="row.isDefault === 1" type="success" size="small" style="margin-left: 8px">默认</el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="configKey" label="配置Key" width="150" />
                <el-table-column prop="storageTypeName" label="存储类型" width="120">
                    <template #default="{ row }">
                        <el-tag :type="getTypeTagColor(row.storageType)">{{ row.storageTypeName }}</el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="endpoint" label="Endpoint/Region" min-width="180">
                    <template #default="{ row }">
                        {{ row.endpoint || row.region || '-' }}
                    </template>
                </el-table-column>
                <el-table-column prop="bucket" label="Bucket" width="250">
                    <template #default="{ row }">
                        {{ row.bucket || row.basePath || '-' }}
                    </template>
                </el-table-column>
                <el-table-column prop="state" label="状态" width="100">
                    <template #default="{ row }">
                        <el-switch v-auth="'system:storage:state'" v-model="row.state" :active-value="1" :inactive-value="0"
                            @change="handleStateChange(row)" :disabled="row.isDefault === 1" />
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="280" fixed="right">
                    <template #default="{ row }">
                        <el-button v-auth="'system:storage:save'" type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
                        <el-button v-auth="'system:storage:test'" type="success" link size="small" @click="handleTest(row)">测试</el-button>
                        <el-button v-auth="'system:storage:setDefault'" type="warning" link size="small" @click="handleSetDefault(row)"
                            v-if="row.isDefault !== 1 && row.state === 1">设为默认</el-button>
                        <el-button v-auth="'system:storage:delete'" type="danger" link size="small" @click="handleDelete(row)"
                            :disabled="row.isDefault === 1">删除</el-button>
                    </template>
                </el-table-column>
            </el-table>
        </el-main>
    </el-container>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
        <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
            <el-form-item label="配置Key" prop="configKey">
                <el-input v-model="formData.configKey" placeholder="唯一标识，如: aliyun_oss_1" />
            </el-form-item>
            <el-form-item label="配置名称" prop="configName">
                <el-input v-model="formData.configName" placeholder="如: 阿里云OSS-华东" />
            </el-form-item>
            <el-form-item label="存储类型" prop="storageType">
                <el-select v-model="formData.storageType" placeholder="选择存储类型" style="width: 100%">
                    <el-option label="本地存储" value="local" />
                    <el-option label="阿里云OSS" value="aliyun_oss" />
                    <el-option label="腾讯云COS" value="tencent_cos" />
                    <el-option label="MinIO" value="minio" />
                </el-select>
            </el-form-item>

            <!-- 本地存储配置 -->
            <template v-if="formData.storageType === 'local'">
                <el-form-item label="存储路径" prop="basePath">
                    <el-input v-model="formData.basePath" placeholder="如: /data/upload" />
                </el-form-item>
                <el-form-item label="访问域名" prop="domain">
                    <el-input v-model="formData.domain" placeholder="如: https://static.example.com（可选）" />
                </el-form-item>
            </template>

            <!-- 阿里云OSS配置 -->
            <template v-if="formData.storageType === 'aliyun_oss'">
                <el-form-item label="Endpoint" prop="endpoint">
                    <el-input v-model="formData.endpoint" placeholder="如: oss-cn-hangzhou.aliyuncs.com" />
                </el-form-item>
                <el-form-item label="AccessKeyId" prop="accessKey">
                    <el-input v-model="formData.accessKey" placeholder="阿里云AccessKey ID" />
                </el-form-item>
                <el-form-item label="SecretKey" prop="secretKey">
                    <el-input v-model="formData.secretKey" type="password" show-password
                        :placeholder="isEdit ? '不修改请留空' : '阿里云AccessKey Secret'" />
                </el-form-item>
                <el-form-item label="Bucket" prop="bucket">
                    <el-input v-model="formData.bucket" placeholder="Bucket名称" />
                </el-form-item>
                <el-form-item label="访问域名" prop="domain">
                    <el-input v-model="formData.domain" placeholder="自定义域名（可选）" />
                </el-form-item>
            </template>

            <!-- 腾讯云COS配置 -->
            <template v-if="formData.storageType === 'tencent_cos'">
                <el-form-item label="Region" prop="region">
                    <el-input v-model="formData.region" placeholder="如: ap-guangzhou" />
                </el-form-item>
                <el-form-item label="SecretId" prop="accessKey">
                    <el-input v-model="formData.accessKey" placeholder="腾讯云SecretId" />
                </el-form-item>
                <el-form-item label="SecretKey" prop="secretKey">
                    <el-input v-model="formData.secretKey" type="password" show-password
                        :placeholder="isEdit ? '不修改请留空' : '腾讯云SecretKey'" />
                </el-form-item>
                <el-form-item label="Bucket" prop="bucket">
                    <el-input v-model="formData.bucket" placeholder="Bucket名称（含AppId后缀）" />
                </el-form-item>
                <el-form-item label="访问域名" prop="domain">
                    <el-input v-model="formData.domain" placeholder="自定义域名（可选）" />
                </el-form-item>
            </template>

            <!-- MinIO配置 -->
            <template v-if="formData.storageType === 'minio'">
                <el-form-item label="Endpoint" prop="endpoint">
                    <el-input v-model="formData.endpoint" placeholder="如: http://minio.example.com:9000" />
                </el-form-item>
                <el-form-item label="AccessKey" prop="accessKey">
                    <el-input v-model="formData.accessKey" placeholder="MinIO AccessKey" />
                </el-form-item>
                <el-form-item label="SecretKey" prop="secretKey">
                    <el-input v-model="formData.secretKey" type="password" show-password
                        :placeholder="isEdit ? '不修改请留空' : 'MinIO SecretKey'" />
                </el-form-item>
                <el-form-item label="Bucket" prop="bucket">
                    <el-input v-model="formData.bucket" placeholder="Bucket名称" />
                </el-form-item>
            </template>

            <el-form-item label="备注">
                <el-input v-model="formData.remark" type="textarea" :rows="2" placeholder="备注信息" />
            </el-form-item>
        </el-form>
        <template #footer>
            <el-button @click="dialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
        </template>
    </el-dialog>
</template>

<script>
export default {
    name: "StorageConfig",
    data() {
        return {
            loading: false,
            tableData: [],
            dialogVisible: false,
            dialogTitle: '新增存储配置',
            isEdit: false,
            submitLoading: false,
            formData: {
                id: null,
                configKey: '',
                configName: '',
                storageType: 'local',
                endpoint: '',
                region: '',
                accessKey: '',
                secretKey: '',
                bucket: '',
                basePath: '',
                domain: '',
                remark: ''
            },
            formRules: {
                configKey: [{ required: true, message: '请输入配置Key', trigger: 'blur' }],
                configName: [{ required: true, message: '请输入配置名称', trigger: 'blur' }],
                storageType: [{ required: true, message: '请选择存储类型', trigger: 'change' }]
            }
        }
    },
    mounted() {
        this.loadData();
    },
    methods: {
        async loadData() {
            this.loading = true;
            try {
                const res = await this.$API.system.storageConfig.list.get();
                this.tableData = res.data || [];
            } catch (e) {
                this.$message.error('加载数据失败');
            } finally {
                this.loading = false;
            }
        },
        getTypeTagColor(type) {
            const colors = {
                local: 'info',
                aliyun_oss: 'warning',
                tencent_cos: 'success',
                minio: 'primary'
            };
            return colors[type] || 'info';
        },
        handleAdd() {
            this.dialogTitle = '新增存储配置';
            this.isEdit = false;
            this.formData = {
                id: null,
                configKey: '',
                configName: '',
                storageType: 'local',
                endpoint: '',
                region: '',
                accessKey: '',
                secretKey: '',
                bucket: '',
                basePath: '',
                domain: '',
                remark: ''
            };
            this.dialogVisible = true;
        },
        handleEdit(row) {
            this.dialogTitle = '编辑存储配置';
            this.isEdit = true;
            this.formData = {
                id: row.id,
                configKey: row.configKey,
                configName: row.configName,
                storageType: row.storageType,
                endpoint: row.endpoint || '',
                region: row.region || '',
                accessKey: '', // 编辑时不回显AccessKey
                secretKey: '',
                bucket: row.bucket || '',
                basePath: row.basePath || '',
                domain: row.domain || '',
                remark: row.remark || ''
            };
            this.dialogVisible = true;
        },
        async handleSubmit() {
            try {
                await this.$refs.formRef.validate();
            } catch {
                return;
            }

            this.submitLoading = true;
            try {
                if (this.isEdit) {
                    await this.$API.system.storageConfig.update.put(this.formData);
                    this.$message.success('修改成功');
                } else {
                    await this.$API.system.storageConfig.save.post(this.formData);
                    this.$message.success('新增成功');
                }
                this.dialogVisible = false;
                this.loadData();
            } catch (e) {
                this.$message.error(e.message || '操作失败');
            } finally {
                this.submitLoading = false;
            }
        },
        async handleDelete(row) {
            try {
                await this.$confirm('确定要删除该存储配置吗？', '提示', { type: 'warning' });
                await this.$API.system.storageConfig.delete.delete(row.id);
                this.$message.success('删除成功');
                this.loadData();
            } catch (e) {
                if (e !== 'cancel') {
                    this.$message.error(e.message || '删除失败');
                }
            }
        },
        async handleSetDefault(row) {
            try {
                await this.$confirm(`确定要将"${row.configName}"设为默认存储吗？`, '提示');
                await this.$API.system.storageConfig.setDefault.put(row.id);
                this.$message.success('设置成功');
                this.loadData();
            } catch (e) {
                if (e !== 'cancel') {
                    this.$message.error(e.message || '操作失败');
                }
            }
        },
        async handleStateChange(row) {
            try {
                await this.$API.system.storageConfig.updateState.put(row.id, row.state);
                this.$message.success(row.state === 1 ? '启用成功' : '禁用成功');
            } catch (e) {
                // 恢复状态
                row.state = row.state === 1 ? 0 : 1;
                this.$message.error(e.message || '操作失败');
            }
        },
        async handleTest(row) {
            try {
                const res = await this.$API.system.storageConfig.testConnection.post(row.id);
                if (res.data) {
                    this.$message.success('连接测试成功');
                } else {
                    this.$message.error('连接测试失败');
                }
            } catch (e) {
                this.$message.error(e.message || '连接测试失败');
            }
        }
    }
}
</script>

<style scoped>
.el-header {
    display: flex;
    align-items: center;
    background: #fff;
    border-bottom: 1px solid #eee;
}
</style>
