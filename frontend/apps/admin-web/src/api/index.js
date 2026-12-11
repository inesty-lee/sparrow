/**
 * @description 自动import导入所有 api 模块
 */

// 导入model目录下的API
const modelFiles = require.context('./model', true, /\.js$/)
// 导入cms目录下的API
const cmsFiles = require.context('./cms', true, /\.js$/)
// 导入crm目录下的API
const crmFiles = require.context('./crm', true, /\.js$/)
// 导入wms目录下的API
const wmsFiles = require.context('./wms', true, /\.js$/)
// 导入mes目录下的API
const mesFiles = require.context('./mes', true, /\.js$/)
const modules = {}

// 处理model目录的模块
modelFiles.keys().forEach((key) => {
	// 移除 ./ 和 .js，保留目录结构作为命名空间
	const moduleName = key.replace(/^\.\//, '').replace(/\.js$/, '')
	const moduleNames = moduleName.split('/')
	
	// 如果是子目录中的文件，创建嵌套对象
	if (moduleNames.length > 1) {
		let current = modules
		for (let i = 0; i < moduleNames.length - 1; i++) {
			if (!current[moduleNames[i]]) {
				current[moduleNames[i]] = {}
			}
			current = current[moduleNames[i]]
		}
		current[moduleNames[moduleNames.length - 1]] = modelFiles(key).default
	} else {
		// 根目录文件直接挂载
		modules[moduleNames[0]] = modelFiles(key).default
	}
})

// 处理cms目录的模块
cmsFiles.keys().forEach((key) => {
	// 移除 ./ 和 .js，保留目录结构作为命名空间
	const moduleName = key.replace(/^\.\//, '').replace(/\.js$/, '')
	const moduleNames = moduleName.split('/')
	
	// 创建cms命名空间
	if (!modules['cms']) {
		modules['cms'] = {}
	}
	
	// 如果是子目录中的文件，创建嵌套对象
	if (moduleNames.length > 1) {
		let current = modules['cms']
		for (let i = 0; i < moduleNames.length - 1; i++) {
			if (!current[moduleNames[i]]) {
				current[moduleNames[i]] = {}
			}
			current = current[moduleNames[i]]
		}
		current[moduleNames[moduleNames.length - 1]] = cmsFiles(key).default
	} else {
		// 根目录文件直接挂载到cms下
		modules['cms'][moduleNames[0]] = cmsFiles(key).default
	}
})

// 处理crm目录的模块
crmFiles.keys().forEach((key) => {
	const moduleName = key.replace(/^\.\//, '').replace(/\.js$/, '')
	const moduleNames = moduleName.split('/')
	
	if (!modules['crm']) {
		modules['crm'] = {}
	}
	
	if (moduleNames.length > 1) {
		let current = modules['crm']
		for (let i = 0; i < moduleNames.length - 1; i++) {
			if (!current[moduleNames[i]]) {
				current[moduleNames[i]] = {}
			}
			current = current[moduleNames[i]]
		}
		current[moduleNames[moduleNames.length - 1]] = crmFiles(key).default
	} else {
		modules['crm'][moduleNames[0]] = crmFiles(key).default
	}
})

// 处理wms目录的模块
wmsFiles.keys().forEach((key) => {
	const moduleName = key.replace(/^\.\//, '').replace(/\.js$/, '')
	const moduleNames = moduleName.split('/')
	
	if (!modules['wms']) {
		modules['wms'] = {}
	}
	
	if (moduleNames.length > 1) {
		let current = modules['wms']
		for (let i = 0; i < moduleNames.length - 1; i++) {
			if (!current[moduleNames[i]]) {
				current[moduleNames[i]] = {}
			}
			current = current[moduleNames[i]]
		}
		current[moduleNames[moduleNames.length - 1]] = wmsFiles(key).default
	} else {
		modules['wms'][moduleNames[0]] = wmsFiles(key).default
	}
})

// 处理mes目录的模块
mesFiles.keys().forEach((key) => {
	const moduleName = key.replace(/^\.\//, '').replace(/\.js$/, '')
	const moduleNames = moduleName.split('/')
	
	if (!modules['mes']) {
		modules['mes'] = {}
	}
	
	if (moduleNames.length > 1) {
		let current = modules['mes']
		for (let i = 0; i < moduleNames.length - 1; i++) {
			if (!current[moduleNames[i]]) {
				current[moduleNames[i]] = {}
			}
			current = current[moduleNames[i]]
		}
		current[moduleNames[moduleNames.length - 1]] = mesFiles(key).default
	} else {
		modules['mes'][moduleNames[0]] = mesFiles(key).default
	}
})

export default modules
