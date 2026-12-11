<template>
	<div class="street-card">
		<div v-if="showHead" class="street-head">
			<div>
				<h3>街区漫游</h3>
				<p>程序化 3D 街区：商铺、车辆、行人、路灯与交通设施都可交互，点击商铺进入店内。</p>
			</div>
			<div class="street-tags">
				<el-tag type="success" effect="dark" round>可交互</el-tag>
				<el-tag type="info" effect="plain" round>{{ shopMode ? '店内模式' : '街区模式' }}</el-tag>
			</div>
		</div>

		<div ref="container" class="street-stage" :style="{ height: height + 'px' }">
			<div class="scene-badge">
				<el-icon><el-icon-location-filled/></el-icon>
				<span>{{ shopMode ? currentShop.name : '云栖街区' }}</span>
			</div>
			<div class="scene-hint">拖拽旋转 · 滚轮缩放 · 点击物体查看说明</div>
			<div v-if="hoverTitle && !info" class="hover-tip">{{ hoverTitle }}</div>
			<button v-if="shopMode" class="back-btn" @click.stop="exitShop">
				<el-icon><el-icon-back/></el-icon>
				返回街区
			</button>
			<button v-if="!shopMode" class="time-btn" @click.stop="toggleDayNight">
				<el-icon>
					<el-icon-sunny v-if="dayMode"/>
					<el-icon-moon v-else/>
				</el-icon>
				{{ dayMode ? '切换夜晚' : '切换白天' }}
			</button>

			<transition name="panel">
				<div v-if="info" class="info-panel">
					<div class="info-top">
						<div>
							<h4>{{ info.title }}</h4>
							<span v-if="info.tag" class="info-tag">{{ info.tag }}</span>
						</div>
						<button class="info-close" @click.stop="info = null">×</button>
					</div>
					<p>{{ info.desc }}</p>
					<div v-if="info.price" class="info-price">￥{{ info.price }}</div>
					<div class="info-actions">
						<el-button v-if="info.action === 'enterShop'" type="primary" size="small"
								   @click.stop="enterShop">进入商铺</el-button>
						<el-button v-if="info.action === 'exitShop'" size="small"
								   @click.stop="exitShop">返回街区</el-button>
						<el-button text size="small" @click.stop="info = null">关闭</el-button>
					</div>
				</div>
			</transition>

			<div v-if="error" class="street-error">{{ error }}</div>
		</div>

		<div v-if="showHead" class="street-foot">
			点击商铺进入店内；商品、前台、收银员、咖啡机、冷柜等也都可以点击查看。
		</div>
	</div>
</template>

<script>
import { markRaw } from 'vue'
import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'

const STREET_BG = 0x0b1020
const STREET_FOG = 0x0b1020

const SHOPS = [
	{
		id: 'convenience',
		name: '星屿便利店',
		z: -18,
		accent: 0x34d399,
		signBg: '#064e3b',
		wallColor: 0x263244,
		interiorBg: 0x111827,
		clerk: '店员小屿',
		streetDesc: '24 小时便利店，饮料、零食和日用品都能在这里找到。点击进入店内逛逛。',
		sections: ['饮品区', '零食区', '生活用品'],
		products: [
			{name: '青柠气泡水', price: 5, color: 0x38bdf8, desc: '冰镇青柠气泡水，清爽解渴。'},
			{name: '火腿三明治', price: 12, color: 0xfbbf24, desc: '现做火腿芝士三明治，适合早餐。'},
			{name: '海盐薯片', price: 8, color: 0xf97316, desc: '薄脆海盐味薯片，追剧必备。'},
			{name: '冷萃咖啡', price: 10, color: 0x92400e, desc: '低温萃取的咖啡，口感顺滑。'}
		]
	},
	{
		id: 'coffee',
		name: '云栖咖啡',
		z: 0,
		accent: 0xf59e0b,
		signBg: '#78350f',
		wallColor: 0x3b2a22,
		interiorBg: 0x1c1410,
		clerk: '咖啡师阿岚',
		streetDesc: '街角咖啡店，手冲、拿铁和刚出炉的可颂都很受欢迎。点击进入店内。',
		sections: ['咖啡豆', '现烤面包', '甜点柜'],
		products: [
			{name: '燕麦拿铁', price: 26, color: 0xd97706, desc: '燕麦奶与浓缩咖啡，口感柔和。'},
			{name: '冰美式', price: 22, color: 0x78350f, desc: '双份浓缩加冰水，干净利落。'},
			{name: '黄油可颂', price: 18, color: 0xfcd34d, desc: '外酥内软的黄油可颂。'},
			{name: '巴斯克蛋糕', price: 32, color: 0xf59e0b, desc: '焦香表面，内里绵密。'}
		]
	},
	{
		id: 'bookstore',
		name: '纸间书店',
		z: 18,
		accent: 0x818cf8,
		signBg: '#312e81',
		wallColor: 0x2e2a4a,
		interiorBg: 0x15132a,
		clerk: '店员小纸',
		streetDesc: '安静的小书店，有小说、设计、历史和绘本。点击进入店内翻阅。',
		sections: ['文学小说', '设计艺术', '历史人文'],
		products: [
			{name: '海边理发店', price: 45, color: 0x60a5fa, desc: '一本温柔的小说，适合周末阅读。'},
			{name: '设计中的设计', price: 68, color: 0xa78bfa, desc: '关于设计思考的经典读本。'},
			{name: '人类简史', price: 52, color: 0xf472b6, desc: '从认知革命到科技革命的历史脉络。'},
			{name: '森林绘本', price: 39, color: 0x34d399, desc: '适合亲子共读的森林故事绘本。'}
		]
	}
]

export default {
	name: 'StreetScene',
	props: {
		height: {
			type: Number,
			default: 620
		},
		showHead: {
			type: Boolean,
			default: true
		}
	},
	data() {
		return {
			error: '',
			info: null,
			hoverTitle: '',
			shopMode: false,
			dayMode: false,
			currentShop: { name: '' },
			pendingShop: null,
			three: null
		}
	},
	mounted() {
		this.init()
	},
	beforeUnmount() {
		this.dispose()
	},
	methods: {
		init() {
			const container = this.$refs.container
			const width = container.clientWidth
			const height = container.clientHeight
			try {
				const renderer = markRaw(new THREE.WebGLRenderer({ antialias: true, alpha: false }))
				renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2))
				renderer.setSize(width, height)
				renderer.outputColorSpace = THREE.SRGBColorSpace
				renderer.toneMapping = THREE.ACESFilmicToneMapping
				renderer.toneMappingExposure = 1.1
				renderer.shadowMap.enabled = true
				renderer.shadowMap.type = THREE.PCFSoftShadowMap
				renderer.domElement.className = 'street-canvas'
				container.appendChild(renderer.domElement)

				const scene = markRaw(new THREE.Scene())
				scene.background = new THREE.Color(STREET_BG)
				scene.fog = new THREE.Fog(STREET_FOG, 38, 100)

				const camera = markRaw(new THREE.PerspectiveCamera(42, width / height, 0.1, 220))
				camera.position.set(21, 14, 32)

				const controls = markRaw(new OrbitControls(camera, renderer.domElement))
				controls.enableDamping = true
				controls.dampingFactor = 0.06
				controls.enablePan = false
				controls.target.set(0, 2.2, 0)
				controls.minDistance = 8
				controls.maxDistance = 58
				controls.maxPolarAngle = Math.PI / 2.12

				this.three = markRaw({
					renderer,
					scene,
					camera,
					controls,
					raycaster: new THREE.Raycaster(),
					clock: new THREE.Clock(),
					pointer: new THREE.Vector2(),
					street: null,
					shop: null,
					streetAnimators: [],
					shopAnimators: [],
					cars: [],
					pedestrians: [],
					trafficLights: [],
					streetFog: scene.fog,
					dayNight: {
						hemi: null,
						ambient: null,
						moon: null,
						stars: null,
						nightMaterials: [],
						lampLights: [],
						shopGlowLights: []
					},
					mode: 'street',
					pointerDown: null,
					resizeObserver: null,
					animationId: null
				})

				this.buildStreet()
				this.applyTimeOfDay(this.dayMode)
				this.bindEvents()
				this.animate()
			} catch (e) {
				console.error('街区场景初始化失败', e)
				this.error = '当前浏览器无法初始化 WebGL，请更换浏览器或开启硬件加速'
			}
		},
		bindEvents() {
			const container = this.$refs.container
			this.onResize = () => this.resize()
			this.onPointerDown = (e) => {
				if (e.target !== this.three.renderer.domElement) return
				this.three.pointerDown = {x: e.clientX, y: e.clientY}
			}
			this.onPointerUp = (e) => {
				if (e.target !== this.three.renderer.domElement || !this.three.pointerDown) return
				const dx = e.clientX - this.three.pointerDown.x
				const dy = e.clientY - this.three.pointerDown.y
				this.three.pointerDown = null
				if (dx * dx + dy * dy > 36) return
				this.handleClick(e)
			}
			this.onPointerMove = (e) => {
				if (e.target !== this.three.renderer.domElement) return
				this.handleHover(e)
			}
			this.onPointerLeave = () => {
				this.hoverTitle = ''
				if (this.three) this.three.renderer.domElement.style.cursor = 'grab'
			}
			this.three.resizeObserver = new ResizeObserver(this.onResize)
			this.three.resizeObserver.observe(container)
			container.addEventListener('pointerdown', this.onPointerDown)
			container.addEventListener('pointerup', this.onPointerUp)
			container.addEventListener('pointermove', this.onPointerMove)
			container.addEventListener('pointerleave', this.onPointerLeave)
		},
		buildStreet() {
			const group = new THREE.Group()
			group.name = 'street'
			this.three.street = group
			this.three.scene.add(group)

			this.addLighting(group)
			this.addGround(group)
			this.addRoad(group)
			this.addShops(group)
			this.addBackgroundBuildings(group)
			this.addStreetFurniture(group)
			this.addVehicles(group)
			this.addPedestrians(group)
		},
		addLighting(group) {
			const hemi = new THREE.HemisphereLight(0xbfd4ff, 0x0b1020, 0.85)
			const ambient = new THREE.AmbientLight(0x64748b, 0.35)
			group.add(hemi)
			group.add(ambient)

			const moon = new THREE.DirectionalLight(0xc7d2fe, 2.2)
			moon.position.set(-18, 26, 12)
			moon.castShadow = true
			moon.shadow.mapSize.set(2048, 2048)
			moon.shadow.camera.left = -45
			moon.shadow.camera.right = 45
			moon.shadow.camera.top = 45
			moon.shadow.camera.bottom = -45
			moon.shadow.camera.near = 1
			moon.shadow.camera.far = 90
			moon.shadow.bias = -0.0004
			group.add(moon)

			const sky = new THREE.Points(
				this.makeStarGeometry(700),
				new THREE.PointsMaterial({color: 0xdbeafe, size: 0.13, transparent: true, opacity: 0.7, depthWrite: false})
			)
			sky.position.y = 24
			group.add(sky)

			const dayNight = this.three.dayNight
			dayNight.hemi = hemi
			dayNight.ambient = ambient
			dayNight.moon = moon
			dayNight.stars = sky
		},
		makeStarGeometry(count) {
			const positions = new Float32Array(count * 3)
			for (let i = 0; i < count; i++) {
				const index = i * 3
				positions[index] = (Math.random() - 0.5) * 160
				positions[index + 1] = Math.random() * 36
				positions[index + 2] = (Math.random() - 0.5) * 160
			}
			const geometry = new THREE.BufferGeometry()
			geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
			return geometry
		},
		addGround(group) {
			group.add(this.makeBox(110, 0.2, 150, 0x0b1220, {
				y: -0.12, roughness: 1, metalness: 0, castShadow: false
			}))
			group.add(this.makeBox(14, 0.04, 130, 0x1e293b, {
				y: 0.01, roughness: 0.82, metalness: 0.18, castShadow: false
			}))
			group.add(this.makeBox(5, 0.22, 130, 0x334155, {
				x: 9.5, y: 0.11, roughness: 0.9, castShadow: false
			}))
			group.add(this.makeBox(5, 0.22, 130, 0x334155, {
				x: -9.5, y: 0.11, roughness: 0.9, castShadow: false
			}))
			group.add(this.makeBox(0.28, 0.3, 130, 0x475569, {x: 7, y: 0.15, castShadow: false}))
			group.add(this.makeBox(0.28, 0.3, 130, 0x475569, {x: -7, y: 0.15, castShadow: false}))
		},
		addRoad(group) {
			for (let z = -60; z <= 60; z += 6) {
				const dash = this.makeBox(0.16, 0.025, 2.4, 0xf8fafc, {
					y: 0.04, roughness: 0.6, castShadow: false, receiveShadow: false
				})
				dash.position.z = z
				group.add(dash)
			}
			group.add(this.makeBox(0.12, 0.03, 130, 0xe2e8f0, {
				x: 6.4, y: 0.04, castShadow: false
			}))
			group.add(this.makeBox(0.12, 0.03, 130, 0xe2e8f0, {
				x: -6.4, y: 0.04, castShadow: false
			}))
			// 斑马线
			for (let i = 0; i < 8; i++) {
				const stripe = this.makeBox(0.8, 0.03, 3.4, 0xf8fafc, {
					x: -5.6 + i * 1.6, y: 0.045, z: 8, castShadow: false
				})
				group.add(stripe)
			}
			// 路面箭头
			const arrow = new THREE.Mesh(
				new THREE.ConeGeometry(0.35, 1.1, 3),
				new THREE.MeshBasicMaterial({color: 0xf8fafc})
			)
			arrow.rotation.x = -Math.PI / 2
			arrow.rotation.z = Math.PI
			arrow.position.set(3.2, 0.06, -6)
			group.add(arrow)
		},
		addShops(group) {
			for (const shop of SHOPS) {
				const shopGroup = this.buildShopBuilding(shop)
				shopGroup.position.set(10.5, 0, shop.z)
				shopGroup.userData.info = {
					title: shop.name,
					desc: shop.streetDesc,
					tag: '商铺',
					action: 'enterShop',
					shop
				}
				group.add(shopGroup)
			}
		},
		buildShopBuilding(shop) {
			const group = new THREE.Group()
			const body = this.makeBox(7, 5.5, 7, 0x1e293b, {y: 2.75, roughness: 0.7})
			group.add(body)
			const upper = this.makeBox(7.1, 0.3, 7.1, shop.accent, {
				y: 5.45, roughness: 0.55, metalness: 0.2
			})
			group.add(upper)
			const door = this.makeBox(0.08, 2.5, 1.5, shop.accent, {
				x: -3.54, y: 1.25, z: 0, emissive: shop.accent, emissiveIntensity: 0.18
			})
			group.add(door)
			this.addNightMaterial(door.material, 0.18)
			for (const z of [-2.15, 2.15]) {
				const window = this.makeBox(0.06, 1.5, 1.9, 0x93c5fd, {
					x: -3.55, y: 1.55, z, emissive: 0x93c5fd, emissiveIntensity: 0.55, roughness: 0.2
				})
				group.add(window)
				this.addNightMaterial(window.material, 0.55)
			}
			const awning = this.makeBox(0.9, 0.14, 5.9, shop.accent, {
				x: -3.8, y: 2.7, z: 0, roughness: 0.5, metalness: 0.15
			})
			group.add(awning)
			const sign = this.makeTextPlane(shop.name, 4.6, 0.95, {
				bg: shop.signBg,
				color: '#ffffff',
				font: 'bold 76px "Microsoft YaHei", sans-serif'
			})
			sign.position.set(-3.57, 3.95, 0)
			sign.rotation.y = -Math.PI / 2
			group.add(sign)
			for (const z of [-1.9, 1.9]) {
				const window = this.makeBox(0.06, 1.1, 1.4, 0xc4b5fd, {
					x: -3.55, y: 4.6, z, emissive: 0xc4b5fd, emissiveIntensity: 0.45
				})
				group.add(window)
				this.addNightMaterial(window.material, 0.45)
			}
			const glow = new THREE.PointLight(shop.accent, 12, 12)
			glow.position.set(-2.3, 2.1, 0)
			group.add(glow)
			this.three.dayNight.shopGlowLights.push(glow)
			return group
		},
		addBackgroundBuildings(group) {
			const colors = [0x172033, 0x1d2738, 0x202b3d, 0x182033]
			for (let z = -48; z <= 48; z += 16) {
				const height = 7 + Math.random() * 8
				const building = this.makeBox(10, height, 12, colors[(z + 48) / 16 % colors.length | 0], {
					x: -19, y: height / 2, z, roughness: 0.95, castShadow: false
				})
				group.add(building)
				for (let wy = 2; wy < height - 1; wy += 2.2) {
					for (let wz = -3; wz <= 3; wz += 2) {
						if (Math.random() < 0.25) continue
						const win = this.makeBox(0.06, 0.75, 0.9, 0xfef3c7, {
							x: -13.94, y: wy, z: z + wz,
							emissive: 0xfef3c7, emissiveIntensity: 0.45, castShadow: false, receiveShadow: false
						})
						group.add(win)
						this.addNightMaterial(win.material, 0.45)
					}
				}
			}
			for (let z = -45; z <= 45; z += 18) {
				const height = 8 + Math.random() * 9
				group.add(this.makeBox(12, height, 14, 0x162033, {
					x: 22, y: height / 2, z, roughness: 0.95, castShadow: false
				}))
			}
		},
		addStreetFurniture(group) {
			for (const z of [-36, -22, -8, 8, 22, 36]) {
				group.add(this.buildStreetlight(7.35, z, -1))
				group.add(this.buildStreetlight(-7.35, z, 1))
			}
			group.add(this.buildTrafficLight(7.2, 8, -1))
			group.add(this.buildRoundSign(7.25, 24, -1, '停', '#dc2626', '#ffffff'))
			group.add(this.buildRoundSign(-7.25, -12, 1, '30', '#1d4ed8', '#ffffff'))
			group.add(this.buildRectSign(-7.25, 18, 1, '行人', '#0ea5e9'))
			for (const [x, z] of [[8.7, -28], [8.7, 14], [-8.7, -18], [-8.7, 30]]) {
				group.add(this.buildPlanter(x, z))
			}
			for (const [x, z] of [[8.4, -6], [-8.4, 6]]) {
				group.add(this.buildBench(x, z))
			}
			group.add(this.buildBusStop(-8.5, -4))
		},
		buildStreetlight(x, z, facing) {
			const group = new THREE.Group()
			group.position.set(x, 0.2, z)
			group.add(this.makeCylinder(0.1, 0.14, 6.2, 0x475569, {y: 3.1, metalness: 0.6, roughness: 0.35}))
			const arm = this.makeBox(1.6, 0.1, 0.1, 0x475569, {
				x: facing * 0.8, y: 6.1, metalness: 0.6, roughness: 0.35
			})
			group.add(arm)
			const lamp = this.makeBox(0.55, 0.18, 0.42, 0xfff7d6, {
				x: facing * 1.55, y: 6.02, emissive: 0xffd28a, emissiveIntensity: 1.6
			})
			group.add(lamp)
			this.addNightMaterial(lamp.material, 1.6)
			// 控制点光源数量，避免整条街灯光过多影响性能
			if (z === -22 || z === 8 || z === 22) {
				const light = new THREE.PointLight(0xffd28a, 24, 22)
				light.position.set(facing * 1.55, 5.9, 0)
				group.add(light)
				this.three.dayNight.lampLights.push(light)
			}
			group.userData.info = {
				title: '路灯',
				desc: '夜间照明设施，灯头采用暖色光源，照亮人行道和店铺入口。',
				tag: '公共设施'
			}
			return group
		},
		buildTrafficLight(x, z, facing) {
			const group = new THREE.Group()
			group.position.set(x, 0.2, z)
			group.add(this.makeCylinder(0.09, 0.12, 3.5, 0x334155, {y: 1.75, metalness: 0.5}))
			group.add(this.makeBox(0.42, 1.25, 0.34, 0x111827, {y: 3.1}))
			const colors = [0xef4444, 0xf59e0b, 0x22c55e]
			const materials = []
			colors.forEach((color, index) => {
				const material = new THREE.MeshStandardMaterial({
					color,
					emissive: color,
					emissiveIntensity: 0.08,
					roughness: 0.35
				})
				const lamp = new THREE.Mesh(new THREE.SphereGeometry(0.13, 18, 12), material)
				lamp.position.set(0, 3.52 - index * 0.4, 0.19)
				group.add(lamp)
				materials.push(material)
			})
			this.three.trafficLights.push({materials, phase: 0})
			group.userData.info = {
				title: '交通信号灯',
				desc: '红绿灯会循环切换，提醒车辆和行人有序通行。',
				tag: '交通设施'
			}
			return group
		},
		buildRoundSign(x, z, facing, text, bg, fg) {
			const group = new THREE.Group()
			group.position.set(x, 0.2, z)
			group.add(this.makeCylinder(0.055, 0.075, 2.4, 0x64748b, {y: 1.2, metalness: 0.5}))
			const plane = this.makeTextPlane(text, 1.35, 1.35, {
				bg, color: fg, round: true, font: 'bold 112px "Microsoft YaHei", sans-serif'
			})
			plane.position.set(0, 2.65, 0)
			plane.rotation.y = facing > 0 ? Math.PI / 2 : -Math.PI / 2
			group.add(plane)
			group.userData.info = {
				title: text === '停' ? '停车让行标志' : '限速标志',
				desc: text === '停' ? '车辆经过路口时需停车观察，确认安全后通行。' : '该路段最高限速 30 公里/小时。',
				tag: '交通标识'
			}
			return group
		},
		buildRectSign(x, z, facing, text, bg) {
			const group = new THREE.Group()
			group.position.set(x, 0.2, z)
			group.add(this.makeCylinder(0.055, 0.075, 2.2, 0x64748b, {y: 1.1, metalness: 0.5}))
			const plane = this.makeTextPlane(text, 1.35, 0.9, {
				bg, color: '#ffffff', font: 'bold 88px "Microsoft YaHei", sans-serif'
			})
			plane.position.set(0, 2.45, 0)
			plane.rotation.y = facing > 0 ? Math.PI / 2 : -Math.PI / 2
			group.add(plane)
			group.userData.info = {
				title: '人行横道标志',
				desc: '前方设有斑马线，车辆需减速让行，行人请走人行横道。',
				tag: '交通标识'
			}
			return group
		},
		buildPlanter(x, z) {
			const group = new THREE.Group()
			group.position.set(x, 0.2, z)
			group.add(this.makeBox(1.1, 0.5, 1.1, 0x475569, {y: 0.25, roughness: 0.8}))
			group.add(this.makeCylinder(0.12, 0.18, 1.5, 0x78350f, {y: 1.25}))
			group.add(new THREE.Mesh(
				new THREE.IcosahedronGeometry(0.85, 1),
				new THREE.MeshStandardMaterial({color: 0x22c55e, roughness: 0.85})
			).translateY(2.2))
			group.userData.info = {
				title: '街边绿植',
				desc: '人行道旁的景观树，为街区增加一点自然气息。',
				tag: '公共设施'
			}
			return group
		},
		buildBench(x, z) {
			const group = new THREE.Group()
			group.position.set(x, 0.2, z)
			group.add(this.makeBox(1.9, 0.12, 0.62, 0x92400e, {y: 0.62, roughness: 0.7}))
			group.add(this.makeBox(1.9, 0.6, 0.1, 0x92400e, {y: 0.9, z: -0.26}))
			for (const dx of [-0.7, 0.7]) {
				group.add(this.makeBox(0.1, 0.55, 0.55, 0x334155, {x: dx, y: 0.3, metalness: 0.5}))
			}
			group.userData.info = {
				title: '休息长椅',
				desc: '供行人休息的木制长椅，旁边就是商铺和路灯。',
				tag: '公共设施'
			}
			return group
		},
		buildBusStop(x, z) {
			const group = new THREE.Group()
			group.position.set(x, 0.2, z)
			group.add(this.makeBox(2.6, 0.12, 1.4, 0x334155, {y: 2.5}))
			group.add(this.makeBox(0.12, 2.4, 1.3, 0x475569, {x: -1.2, y: 1.3}))
			group.add(this.makeBox(2.5, 1.9, 0.08, 0x1e293b, {y: 1.2, z: -0.6, transparent: true, opacity: 0.6}))
			const sign = this.makeTextPlane('公交站', 1.6, 0.5, {
				bg: '#0f766e', color: '#ecfeff', font: 'bold 64px "Microsoft YaHei", sans-serif'
			})
			sign.position.set(0, 2.95, 0.7)
			group.add(sign)
			group.userData.info = {
				title: '公交站台',
				desc: '街区公交停靠点，可以在这里等车，也可以坐下来休息。',
				tag: '公共设施'
			}
			return group
		},
		addVehicles(group) {
			const configs = [
				{color: 0x3b82f6, x: 3.1, z: -26, dir: 1, speed: 8},
				{color: 0xf97316, x: 3.1, z: 14, dir: 1, speed: 6.5},
				{color: 0xef4444, x: -3.1, z: 28, dir: -1, speed: 7.5},
				{color: 0x22c55e, x: -3.1, z: -2, dir: -1, speed: 9}
			]
			configs.forEach((config, index) => {
				const car = this.buildCar(config.color, index)
				car.position.set(config.x, 0.12, config.z)
				car.rotation.y = config.dir > 0 ? 0 : Math.PI
				group.add(car)
				this.three.cars.push({
					group: car,
					dir: config.dir,
					speed: config.speed,
					laneX: config.x
				})
			})
		},
		buildCar(color, index) {
			const group = new THREE.Group()
			group.add(this.makeBox(1.8, 0.55, 3.5, color, {y: 0.48, roughness: 0.32, metalness: 0.45}))
			group.add(this.makeBox(1.55, 0.55, 1.8, 0x0f172a, {
				y: 0.98, z: -0.1, roughness: 0.18, metalness: 0.55
			}))
			group.add(this.makeBox(1.58, 0.28, 1.86, color, {y: 1.28, z: -0.1, roughness: 0.35, metalness: 0.4}))
			for (const x of [-0.88, 0.88]) {
				for (const z of [-1.12, 1.12]) {
					const wheel = this.makeCylinder(0.34, 0.34, 0.22, 0x0b0f19, {
						x, y: 0.34, z, roughness: 0.9, metalness: 0.1
					})
					wheel.rotation.z = Math.PI / 2
					group.add(wheel)
				}
			}
			for (const x of [-0.62, 0.62]) {
				const headlight = this.makeBox(0.28, 0.16, 0.06, 0xfff2b8, {
					x, y: 0.55, z: 1.78, emissive: 0xfff2b8, emissiveIntensity: 1.2
				})
				const taillight = this.makeBox(0.25, 0.13, 0.06, 0xff3b30, {
					x, y: 0.55, z: -1.78, emissive: 0xff3b30, emissiveIntensity: 1.1
				})
				group.add(headlight)
				group.add(taillight)
				this.addNightMaterial(headlight.material, 1.2)
				this.addNightMaterial(taillight.material, 1.1)
			}
			group.userData.info = {
				title: '街区车辆',
				desc: '车辆沿车道缓慢行驶，车头灯和尾灯在夜间会亮起。',
				tag: '车辆'
			}
			return group
		},
		addPedestrians(group) {
			const configs = [
				{color: 0xf97316, x: 8.4, z: -30, dir: 1, speed: 1.1},
				{color: 0x38bdf8, x: 8.4, z: 6, dir: 1, speed: 0.85},
				{color: 0xf472b6, x: -8.4, z: 22, dir: -1, speed: 1},
				{color: 0x22c55e, x: -8.4, z: -8, dir: -1, speed: 0.75},
				{color: 0xa78bfa, x: 8.4, z: 34, dir: -1, speed: 0.95},
				{color: 0xfbbf24, x: -8.4, z: 42, dir: 1, speed: 0.8}
			]
			configs.forEach((config, index) => {
				const person = this.buildPedestrian(config.color, index)
				person.position.set(config.x, 0.22, config.z)
				person.rotation.y = config.dir > 0 ? 0 : Math.PI
				group.add(person)
				this.three.pedestrians.push({
					group: person,
					dir: config.dir,
					speed: config.speed,
					phase: index * 1.7
				})
			})
		},
		buildPedestrian(color, index) {
			const group = new THREE.Group()
			const body = this.makeCylinder(0.22, 0.28, 0.95, color, {
				y: 0.9, roughness: 0.75
			})
			group.add(body)
			group.add(new THREE.Mesh(
				new THREE.SphereGeometry(0.2, 16, 12),
				new THREE.MeshStandardMaterial({color: 0xf1c7a7, roughness: 0.8})
			).translateY(1.58))
			const legMaterial = new THREE.MeshStandardMaterial({color: 0x1e293b, roughness: 0.8})
			const legs = []
			const arms = []
			for (const x of [-0.13, 0.13]) {
				const leg = new THREE.Mesh(new THREE.CylinderGeometry(0.07, 0.08, 0.52, 8), legMaterial)
				leg.position.set(x, 0.32, 0)
				group.add(leg)
				legs.push(leg)
				const arm = new THREE.Mesh(new THREE.CylinderGeometry(0.055, 0.06, 0.55, 8), legMaterial)
				arm.position.set(x * 1.55, 1.0, 0)
				arm.rotation.z = x > 0 ? -0.22 : 0.22
				group.add(arm)
				arms.push(arm)
			}
			group.userData.info = {
				title: '街区行人',
				desc: '行人正在人行道上散步，点击不同的人可以看到相同的说明。',
				tag: '行人'
			}
			group.userData.legs = legs
			group.userData.arms = arms
			return group
		},
		buildShopInterior(shop) {
			const group = new THREE.Group()
			group.name = 'shop-' + shop.id
			group.add(this.makeBox(12, 0.2, 9, 0x5b4636, {
				y: -0.1, roughness: 0.8, side: THREE.DoubleSide
			}))
			group.add(this.makeBox(12, 4.2, 0.2, shop.wallColor, {
				y: 2.1, z: -4.5, roughness: 0.9, side: THREE.DoubleSide
			}))
			group.add(this.makeBox(0.2, 4.2, 9, 0x1f2937, {
				x: -6, y: 2.1, roughness: 0.9, side: THREE.DoubleSide
			}))
			group.add(this.makeBox(0.2, 4.2, 9, 0x1f2937, {
				x: 6, y: 2.1, roughness: 0.9, side: THREE.DoubleSide
			}))
			group.add(this.makeBox(12, 0.16, 9, 0x27272a, {
				y: 4.18, roughness: 0.9, side: THREE.DoubleSide
			}))
			group.add(this.makeBox(12.05, 0.1, 0.1, shop.accent, {
				y: 0.02, z: 4.42, emissive: shop.accent, emissiveIntensity: 0.5
			}))
			group.add(this.makeBox(12.05, 0.1, 0.1, shop.accent, {
				y: 0.02, z: -4.42, emissive: shop.accent, emissiveIntensity: 0.5
			}))

			const sign = this.makeTextPlane(shop.name, 5.4, 1.05, {
				bg: shop.signBg,
				color: '#ffffff',
				font: 'bold 80px "Microsoft YaHei", sans-serif'
			})
			sign.position.set(0, 3.5, -4.37)
			group.add(sign)

			const welcome = this.makeTextPlane('欢迎光临', 2.2, 0.5, {
				bg: 'rgba(0,0,0,0)',
				color: '#fef3c7',
				font: 'bold 62px "Microsoft YaHei", sans-serif',
				transparent: true
			})
			welcome.position.set(0, 2.7, -4.34)
			group.add(welcome)

			this.addShopLighting(group, shop)
			this.addShelves(group, shop)
			this.addCounter(group, shop)
			this.addShopEquipment(group, shop)
			this.addShopPlants(group, shop)
			return group
		},
		addShopLighting(group, shop) {
			group.add(new THREE.AmbientLight(0xfff4e6, 0.9))
			for (const x of [-3.2, 0, 3.2]) {
				const panel = this.makeBox(1.4, 0.05, 0.5, 0xfff2d6, {
					x, y: 4.1, z: -0.6, emissive: 0xffd9a0, emissiveIntensity: 1.8
				})
				group.add(panel)
				const light = new THREE.PointLight(0xffd9a0, 16, 12)
				light.position.set(x, 3.7, -0.5)
				group.add(light)
			}
			const accent = new THREE.PointLight(shop.accent, 8, 8)
			accent.position.set(0, 2.5, -3.8)
			group.add(accent)
		},
		addShelves(group, shop) {
			const shelfXs = [-3.7, -1.25, 1.2]
			shop.sections.forEach((section, shelfIndex) => {
				const shelf = this.buildShelf(shop, section, shelfIndex)
				shelf.position.set(shelfXs[shelfIndex], 0, -3.35)
				group.add(shelf)
			})
		},
		buildShelf(shop, section, shelfIndex) {
			const group = new THREE.Group()
			group.add(this.makeBox(0.12, 2.65, 0.8, 0x475569, {x: -1.08, y: 1.33, metalness: 0.3}))
			group.add(this.makeBox(0.12, 2.65, 0.8, 0x475569, {x: 1.08, y: 1.33, metalness: 0.3}))
			for (const y of [0.35, 0.95, 1.55, 2.15, 2.62]) {
				group.add(this.makeBox(2.2, 0.08, 0.8, 0x64748b, {y, metalness: 0.2}))
			}
			const label = this.makeTextPlane(section, 1.8, 0.32, {
				bg: '#0f172a', color: '#e2e8f0', font: 'bold 44px "Microsoft YaHei", sans-serif'
			})
			label.position.set(0, 2.95, 0.05)
			group.add(label)
			for (let row = 0; row < 3; row++) {
				for (let col = 0; col < 3; col++) {
					const product = shop.products[(row * 3 + col + shelfIndex) % shop.products.length]
					const box = this.makeBox(0.38, 0.42, 0.28, product.color, {
						x: -0.66 + col * 0.66, y: 0.62 + row * 0.6, z: 0.06,
						roughness: 0.5, metalness: 0.08
					})
					box.userData.info = {
						title: product.name,
						desc: product.desc,
						tag: '商品',
						price: product.price
					}
					group.add(box)
				}
			}
			group.userData.info = {
				title: section,
				desc: `这里是${section}，货架上的商品都可以点击查看说明和价格。`,
				tag: '货架'
			}
			return group
		},
		addCounter(group, shop) {
			const base = this.makeBox(3.8, 1.0, 0.9, 0x78350f, {
				x: 0.2, y: 0.5, z: 1.8, roughness: 0.7
			})
			base.userData.info = {
				title: '前台',
				desc: '店铺前台兼收银台，顾客在这里结账、咨询和取货。',
				tag: '前台'
			}
			group.add(base)
			group.add(this.makeBox(4.05, 0.08, 1.05, 0xd6a35c, {
				x: 0.2, y: 1.04, z: 1.8, roughness: 0.45
			}))
			const screen = this.makeBox(0.62, 0.4, 0.04, 0x111827, {
				x: 1.25, y: 1.38, z: 1.52, emissive: 0x38bdf8, emissiveIntensity: 0.35
			})
			screen.rotation.x = -0.12
			screen.userData.info = {
				title: '收银设备',
				desc: '收银机连接着商品条码和支付系统，可以扫码、打印小票。',
				tag: '设备'
			}
			group.add(screen)
			group.add(this.makeBox(0.75, 0.08, 0.38, 0x334155, {
				x: 1.25, y: 1.12, z: 1.72
			}))
			const scanner = this.makeBox(0.18, 0.3, 0.18, 0x475569, {
				x: -1.35, y: 1.2, z: 1.65, emissive: 0x22c55e, emissiveIntensity: 0.2
			})
			scanner.userData.info = {
				title: '扫码枪',
				desc: '用于扫描商品条码，收银时“滴”的一声就完成了识别。',
				tag: '设备'
			}
			group.add(scanner)
			const clerk = this.buildClerk(shop)
			clerk.position.set(1.2, 0, 0.75)
			group.add(clerk)
			this.three.shopAnimators.push((delta, elapsed) => {
				clerk.position.y = Math.sin(elapsed * 2.2) * 0.025
				clerk.userData.arms.forEach((arm, index) => {
					arm.rotation.z = (index === 0 ? -0.22 : 0.22) + Math.sin(elapsed * 2.2 + index) * 0.05
				})
			})
		},
		buildClerk(shop) {
			const group = new THREE.Group()
			group.add(this.makeCylinder(0.26, 0.3, 1.1, shop.accent, {
				y: 1.0, roughness: 0.7
			}))
			group.add(new THREE.Mesh(
				new THREE.SphereGeometry(0.23, 18, 14),
				new THREE.MeshStandardMaterial({color: 0xf1c7a7, roughness: 0.8})
			).translateY(1.7))
			group.add(this.makeBox(0.42, 0.07, 0.34, 0x0f172a, {
				y: 1.53, z: -0.02
			}))
			group.add(this.makeBox(0.32, 0.28, 0.05, 0xffffff, {
				y: 1.0, z: 0.29, roughness: 0.6
			}))
			const arms = []
			for (const x of [-0.33, 0.33]) {
				const arm = this.makeCylinder(0.06, 0.075, 0.62, 0xf1c7a7, {
					x, y: 1.1, roughness: 0.8
				})
				arm.rotation.z = x > 0 ? 0.22 : -0.22
				group.add(arm)
				arms.push(arm)
			}
			group.userData.arms = arms
			group.userData.info = {
				title: shop.clerk,
				desc: `${shop.name}的店员，负责收银、整理货架和回答顾客问题。`,
				tag: '收银员'
			}
			return group
		},
		addShopEquipment(group, shop) {
			// 冷藏柜
			const fridge = new THREE.Group()
			fridge.position.set(-4.9, 0, -1.2)
			fridge.add(this.makeBox(1.4, 2.5, 1.05, 0x0f172a, {y: 1.25, roughness: 0.35, metalness: 0.35}))
			fridge.add(this.makeBox(1.2, 1.9, 0.04, 0x7dd3fc, {
				y: 1.35, z: 0.53, transparent: true, opacity: 0.28, emissive: 0x38bdf8, emissiveIntensity: 0.2
			}))
			for (let i = 0; i < 3; i++) {
				fridge.add(this.makeCylinder(0.08, 0.08, 0.42, [0xf97316, 0x22c55e, 0x38bdf8][i], {
					x: -0.3 + i * 0.3, y: 1.2, z: 0.4
				}))
			}
			fridge.userData.info = {
				title: '冷藏柜',
				desc: '用来冷藏饮料和需要低温保存的商品，玻璃门里能看到一排排饮品。',
				tag: '设备'
			}
			group.add(fridge)

			// 咖啡机
			const coffee = new THREE.Group()
			coffee.position.set(-1.45, 1.15, 1.72)
			coffee.add(this.makeBox(0.55, 0.62, 0.42, 0x334155, {y: 0.3, metalness: 0.45, roughness: 0.3}))
			coffee.add(this.makeBox(0.35, 0.16, 0.03, 0x38bdf8, {
				y: 0.42, z: 0.22, emissive: 0x38bdf8, emissiveIntensity: 0.5
			}))
			coffee.add(this.makeBox(0.18, 0.2, 0.18, 0xf8fafc, {y: 0.06, z: 0.22}))
			coffee.userData.info = {
				title: '现磨咖啡机',
				desc: '一键制作咖啡的设备，店内咖啡的香气就是从这里来的。',
				tag: '设备'
			}
			group.add(coffee)

			// 自助收银机
			const kiosk = new THREE.Group()
			kiosk.position.set(4.6, 0, 2.3)
			kiosk.add(this.makeBox(0.85, 1.75, 0.6, 0x1e293b, {y: 0.88, roughness: 0.35, metalness: 0.3}))
			kiosk.add(this.makeBox(0.55, 0.42, 0.04, 0x0f172a, {
				y: 1.42, z: 0.31, emissive: 0x22c55e, emissiveIntensity: 0.3
			}))
			kiosk.add(this.makeBox(0.45, 0.08, 0.35, 0x475569, {y: 1.05, z: 0.35}))
			kiosk.userData.info = {
				title: '自助收银机',
				desc: '顾客可以自己扫码、支付，减少排队时间。',
				tag: '设备'
			}
			group.add(kiosk)

			// 购物篮
			const baskets = new THREE.Group()
			baskets.position.set(3.2, 0.22, 3.6)
			for (let i = 0; i < 3; i++) {
				baskets.add(this.makeBox(0.7, 0.22, 0.45, i % 2 ? 0xf59e0b : 0x38bdf8, {
					y: i * 0.16, roughness: 0.5
				}))
			}
			baskets.userData.info = {
				title: '购物篮',
				desc: '进店购物时可以使用购物篮，把喜欢的商品放进来。',
				tag: '店内用品'
			}
			group.add(baskets)
		},
		addShopPlants(group, shop) {
			const plant = new THREE.Group()
			plant.position.set(-5.1, 0, -3.8)
			plant.add(this.makeCylinder(0.28, 0.36, 0.6, 0x92400e, {y: 0.3}))
			plant.add(new THREE.Mesh(
				new THREE.IcosahedronGeometry(0.65, 1),
				new THREE.MeshStandardMaterial({color: 0x22c55e, roughness: 0.85})
			).translateY(1.2))
			plant.userData.info = {
				title: '店内绿植',
				desc: '一盆装饰绿植，让店内看起来更有生气。',
				tag: '装饰'
			}
			group.add(plant)

			const mat = this.makeBox(2.4, 0.03, 1.1, shop.accent, {
				y: 0.03, z: 3.7, transparent: true, opacity: 0.6, castShadow: false
			})
			mat.userData.info = {
				title: '入口地垫',
				desc: '印着店铺主题色的入口地垫，欢迎每一位顾客。',
				tag: '装饰'
			}
			group.add(mat)
		},
		addNightMaterial(material, intensity) {
			if (!material || !this.three || !this.three.dayNight) return
			material.userData.nightEmissive = intensity
			this.three.dayNight.nightMaterials.push(material)
		},
		toggleDayNight() {
			if (this.shopMode) return
			this.dayMode = !this.dayMode
			this.applyTimeOfDay(this.dayMode)
		},
		applyTimeOfDay(day) {
			if (!this.three || !this.three.dayNight) return
			const {scene, renderer, dayNight} = this.three
			scene.background = new THREE.Color(day ? 0x9cc9f8 : STREET_BG)
			if (scene.fog) {
				scene.fog.color.set(day ? 0xcfe6ff : STREET_FOG)
				scene.fog.near = day ? 65 : 38
				scene.fog.far = day ? 180 : 100
			}
			if (dayNight.hemi) {
				dayNight.hemi.intensity = day ? 1.25 : 0.85
				dayNight.hemi.color.set(day ? 0xffffff : 0xbfd4ff)
				dayNight.hemi.groundColor.set(day ? 0x94a3b8 : 0x0b1020)
			}
			if (dayNight.ambient) {
				dayNight.ambient.intensity = day ? 0.65 : 0.35
			}
			if (dayNight.moon) {
				dayNight.moon.intensity = day ? 1.5 : 2.2
				dayNight.moon.color.set(day ? 0xffffff : 0xc7d2fe)
			}
			renderer.toneMappingExposure = day ? 1.0 : 1.1
			dayNight.nightMaterials.forEach(material => {
				material.emissiveIntensity = day ? 0.04 : (material.userData.nightEmissive || 0.5)
			})
			dayNight.lampLights.forEach(light => {
				light.visible = !day
			})
			dayNight.shopGlowLights.forEach(light => {
				light.visible = !day
			})
			if (dayNight.stars) {
				dayNight.stars.visible = !day
			}
		},
		handleClick(event) {
			const target = this.pick(event)
			if (!target) return
			const info = target.userData.info
			this.info = {...info}
			this.pendingShop = info.action === 'enterShop' ? info.shop : null
		},
		handleHover(event) {
			const target = this.pick(event)
			this.hoverTitle = target ? target.userData.info.title : ''
			this.three.renderer.domElement.style.cursor = target ? 'pointer' : 'grab'
		},
		pick(event) {
			if (!this.three) return null
			const canvas = this.three.renderer.domElement
			const rect = canvas.getBoundingClientRect()
			if (rect.width === 0 || rect.height === 0) return null
			this.three.pointer.x = ((event.clientX - rect.left) / rect.width) * 2 - 1
			this.three.pointer.y = -((event.clientY - rect.top) / rect.height) * 2 + 1
			this.three.raycaster.setFromCamera(this.three.pointer, this.three.camera)
			const root = this.three.mode === 'shop' ? this.three.shop : this.three.street
			if (!root) return null
			const hits = this.three.raycaster.intersectObjects(root.children, true)
			for (const hit of hits) {
				let object = hit.object
				while (object && object !== root) {
					if (object.userData && object.userData.info) {
						return object
					}
					object = object.parent
				}
			}
			return null
		},
		enterShop() {
			const shop = this.pendingShop || (this.info && this.info.shop)
			if (!shop) return
			this.currentShop = {name: shop.name}
			this.shopMode = true
			this.info = null
			this.hoverTitle = ''
			this.pendingShop = null
			this.three.pointerDown = null
			this.three.mode = 'shop'
			this.three.street.visible = false
			if (this.three.shop) {
				this.three.scene.remove(this.three.shop)
				this.disposeGroup(this.three.shop)
			}
			this.three.shopAnimators = []
			this.three.shop = this.buildShopInterior(shop)
			this.three.scene.add(this.three.shop)
			this.three.scene.background = new THREE.Color(shop.interiorBg || 0x1c1917)
			this.three.scene.fog = null
			this.three.camera.position.set(0, 2.35, 6.9)
			this.three.controls.target.set(0, 1.35, -1.2)
			this.three.controls.minDistance = 2.5
			this.three.controls.maxDistance = 12
			this.three.controls.maxPolarAngle = Math.PI / 2.05
			this.three.controls.update()
			this.three.renderer.domElement.style.cursor = 'grab'
		},
		exitShop() {
			this.shopMode = false
			this.currentShop = {name: ''}
			this.info = null
			this.hoverTitle = ''
			this.pendingShop = null
			this.three.pointerDown = null
			this.three.mode = 'street'
			this.three.street.visible = true
			if (this.three.shop) {
				this.three.scene.remove(this.three.shop)
				this.disposeGroup(this.three.shop)
				this.three.shop = null
			}
			this.three.shopAnimators = []
			this.three.scene.background = new THREE.Color(STREET_BG)
			this.three.scene.fog = this.three.streetFog
			this.three.camera.position.set(21, 14, 32)
			this.three.controls.target.set(0, 2.2, 0)
			this.three.controls.minDistance = 8
			this.three.controls.maxDistance = 58
			this.three.controls.maxPolarAngle = Math.PI / 2.12
			this.three.controls.update()
			this.three.renderer.domElement.style.cursor = 'grab'
			this.applyTimeOfDay(this.dayMode)
		},
		animate() {
			if (!this.three) return
			this.three.animationId = requestAnimationFrame(this.animate)
			const delta = Math.min(this.three.clock.getDelta(), 0.05)
			const elapsed = this.three.clock.elapsedTime
			this.three.controls.update()
			if (this.three.mode === 'street') {
				this.updateStreet(delta, elapsed)
			} else {
				this.three.shopAnimators.forEach(fn => fn(delta, elapsed))
			}
			this.three.renderer.render(this.three.scene, this.three.camera)
		},
		updateStreet(delta, elapsed) {
			for (const car of this.three.cars) {
				car.group.position.z += car.dir * car.speed * delta
				if (car.dir > 0 && car.group.position.z > 62) car.group.position.z = -62
				if (car.dir < 0 && car.group.position.z < -62) car.group.position.z = 62
			}
			for (const person of this.three.pedestrians) {
				person.group.position.z += person.dir * person.speed * delta
				if (person.dir > 0 && person.group.position.z > 62) person.group.position.z = -62
				if (person.dir < 0 && person.group.position.z < -62) person.group.position.z = 62
				person.group.position.y = 0.22 + Math.abs(Math.sin(elapsed * 3 + person.phase)) * 0.035
				person.group.userData.legs.forEach((leg, index) => {
					leg.rotation.x = Math.sin(elapsed * 5 + person.phase + index * Math.PI) * 0.45
				})
				person.group.userData.arms.forEach((arm, index) => {
					arm.rotation.x = Math.sin(elapsed * 5 + person.phase + index * Math.PI) * 0.35
				})
			}
			for (const light of this.three.trafficLights) {
				const phase = Math.floor(elapsed / 2) % 3
				light.materials[0].emissiveIntensity = phase === 0 ? 2.2 : 0.06
				light.materials[1].emissiveIntensity = phase === 1 ? 2.2 : 0.06
				light.materials[2].emissiveIntensity = phase === 2 ? 2.2 : 0.06
			}
		},
		makeBox(w, h, d, color, options = {}) {
			const material = new THREE.MeshStandardMaterial({
				color,
				roughness: options.roughness === undefined ? 0.72 : options.roughness,
				metalness: options.metalness === undefined ? 0.04 : options.metalness,
				emissive: options.emissive === undefined ? 0x000000 : options.emissive,
				emissiveIntensity: options.emissiveIntensity === undefined ? 1 : options.emissiveIntensity,
				transparent: options.transparent === true,
				opacity: options.opacity === undefined ? 1 : options.opacity,
				side: options.side || THREE.FrontSide
			})
			const mesh = new THREE.Mesh(new THREE.BoxGeometry(w, h, d), material)
			mesh.position.set(options.x || 0, options.y || 0, options.z || 0)
			mesh.castShadow = options.castShadow !== false
			mesh.receiveShadow = options.receiveShadow !== false
			return mesh
		},
		makeCylinder(radiusTop, radiusBottom, height, color, options = {}) {
			const material = new THREE.MeshStandardMaterial({
				color,
				roughness: options.roughness === undefined ? 0.6 : options.roughness,
				metalness: options.metalness === undefined ? 0.1 : options.metalness
			})
			const mesh = new THREE.Mesh(new THREE.CylinderGeometry(radiusTop, radiusBottom, height, 16), material)
			mesh.position.set(options.x || 0, options.y || 0, options.z || 0)
			mesh.castShadow = options.castShadow !== false
			mesh.receiveShadow = options.receiveShadow !== false
			return mesh
		},
		makeTextPlane(text, width, height, options = {}) {
			const canvas = document.createElement('canvas')
			canvas.width = 512
			canvas.height = options.round ? 512 : 128
			const context = canvas.getContext('2d')
			const centerX = canvas.width / 2
			const centerY = canvas.height / 2
			context.clearRect(0, 0, canvas.width, canvas.height)
			if (options.bg && options.bg !== 'rgba(0,0,0,0)') {
				if (options.round) {
					context.fillStyle = options.bg
					context.beginPath()
					context.arc(centerX, centerY, Math.min(canvas.width, canvas.height) / 2 - 14, 0, Math.PI * 2)
					context.fill()
					context.strokeStyle = 'rgba(255,255,255,0.75)'
					context.lineWidth = 10
					context.stroke()
				} else {
					context.fillStyle = options.bg
					context.fillRect(0, 0, canvas.width, canvas.height)
				}
			}
			context.fillStyle = options.color || '#ffffff'
			context.textAlign = 'center'
			context.textBaseline = 'middle'
			context.font = options.font || 'bold 64px "Microsoft YaHei", sans-serif'
			context.fillText(text, centerX, centerY + 2)
			const texture = new THREE.CanvasTexture(canvas)
			texture.colorSpace = THREE.SRGBColorSpace
			texture.anisotropy = this.three.renderer.capabilities.getMaxAnisotropy()
			const material = new THREE.MeshBasicMaterial({
				map: texture,
				transparent: options.transparent !== false,
				side: THREE.DoubleSide
			})
			return new THREE.Mesh(new THREE.PlaneGeometry(width, height), material)
		},
		resize() {
			if (!this.three) return
			const container = this.$refs.container
			const width = container.clientWidth
			const height = container.clientHeight
			if (!width || !height) return
			this.three.camera.aspect = width / height
			this.three.camera.updateProjectionMatrix()
			this.three.renderer.setSize(width, height)
		},
		disposeGroup(group) {
			if (!group) return
			group.traverse(object => {
				if (object.geometry) object.geometry.dispose()
				const materials = Array.isArray(object.material) ? object.material : [object.material]
				materials.forEach(material => {
					if (!material) return
					Object.values(material).forEach(value => {
						if (value && value.isTexture) value.dispose()
					})
					material.dispose()
				})
			})
			group.clear()
		},
		dispose() {
			if (!this.three) return
			if (this.three.animationId) cancelAnimationFrame(this.three.animationId)
			if (this.three.resizeObserver) this.three.resizeObserver.disconnect()
			const container = this.$refs.container
			if (container) {
				container.removeEventListener('pointerdown', this.onPointerDown)
				container.removeEventListener('pointerup', this.onPointerUp)
				container.removeEventListener('pointermove', this.onPointerMove)
				container.removeEventListener('pointerleave', this.onPointerLeave)
			}
			if (this.three.controls) this.three.controls.dispose()
			if (this.three.street) this.disposeGroup(this.three.street)
			if (this.three.shop) this.disposeGroup(this.three.shop)
			this.three.scene.clear()
			const canvas = this.three.renderer.domElement
			this.three.renderer.dispose()
			this.three.renderer.forceContextLoss()
			if (canvas && canvas.parentNode) canvas.parentNode.removeChild(canvas)
			this.three = null
		}
	}
}
</script>

<style scoped>
.street-card {
	overflow: hidden;
	background: var(--bg-surface);
	border: 1px solid var(--border-light);
	border-radius: var(--radius-lg);
}

.street-head {
	display: flex;
	align-items: flex-start;
	justify-content: space-between;
	gap: 16px;
	padding: 18px 20px 14px;
}

.street-head h3 {
	margin: 0 0 5px;
	font-size: 16px;
	font-weight: 700;
	color: var(--text-primary);
}

.street-head p {
	margin: 0;
	font-size: 12px;
	line-height: 1.7;
	color: var(--text-muted);
}

.street-tags {
	display: flex;
	flex-shrink: 0;
	gap: 6px;
}

.street-stage {
	position: relative;
	overflow: hidden;
	cursor: grab;
	background: #0b1020;
}

.street-stage:active {
	cursor: grabbing;
}

.street-stage :deep(.street-canvas) {
	display: block;
	width: 100%;
	height: 100%;
}

.scene-badge {
	position: absolute;
	top: 14px;
	left: 50%;
	transform: translateX(-50%);
	display: flex;
	align-items: center;
	gap: 6px;
	padding: 7px 11px;
	border: 1px solid rgba(148, 163, 184, 0.25);
	border-radius: 999px;
	background: rgba(15, 23, 42, 0.72);
	backdrop-filter: blur(8px);
	font-size: 12px;
	color: #e2e8f0;
	pointer-events: none;
}

.scene-hint {
	position: absolute;
	top: 14px;
	right: 14px;
	padding: 7px 11px;
	border-radius: 999px;
	background: rgba(15, 23, 42, 0.62);
	font-size: 11px;
	color: rgba(226, 232, 240, 0.78);
	pointer-events: none;
}

.hover-tip {
	position: absolute;
	top: 50%;
	left: 50%;
	transform: translate(-50%, -50%);
	padding: 6px 12px;
	border-radius: 999px;
	background: rgba(15, 23, 42, 0.78);
	color: #f8fafc;
	font-size: 12px;
	pointer-events: none;
	white-space: nowrap;
}

.back-btn {
	position: absolute;
	top: 14px;
	left: 14px;
	z-index: 3;
	display: flex;
	align-items: center;
	gap: 5px;
	padding: 8px 12px;
	border: 1px solid rgba(148, 163, 184, 0.3);
	border-radius: 999px;
	background: rgba(15, 23, 42, 0.78);
	color: #e2e8f0;
	font-size: 12px;
	cursor: pointer;
	transition: background 0.2s ease;
}

.back-btn:hover {
	background: rgba(30, 41, 59, 0.95);
}

.time-btn {
	position: absolute;
	right: 14px;
	bottom: 14px;
	z-index: 3;
	display: flex;
	align-items: center;
	gap: 5px;
	padding: 8px 12px;
	border: 1px solid rgba(148, 163, 184, 0.3);
	border-radius: 999px;
	background: rgba(15, 23, 42, 0.78);
	color: #e2e8f0;
	font-size: 12px;
	cursor: pointer;
	transition: background 0.2s ease;
}

.time-btn:hover {
	background: rgba(30, 41, 59, 0.95);
}

.info-panel {
	position: absolute;
	left: 18px;
	bottom: 18px;
	z-index: 4;
	width: min(340px, calc(100% - 36px));
	padding: 15px 16px 14px;
	border: 1px solid rgba(148, 163, 184, 0.26);
	border-radius: 14px;
	background: rgba(15, 23, 42, 0.88);
	backdrop-filter: blur(14px);
	box-shadow: 0 12px 36px rgba(0, 0, 0, 0.35);
	color: #e2e8f0;
}

.info-top {
	display: flex;
	align-items: flex-start;
	justify-content: space-between;
	gap: 10px;
}

.info-top h4 {
	margin: 0;
	font-size: 15px;
	font-weight: 600;
	color: #f8fafc;
}

.info-tag {
	display: inline-block;
	margin-top: 5px;
	padding: 2px 7px;
	border-radius: 999px;
	background: rgba(56, 189, 248, 0.14);
	color: #7dd3fc;
	font-size: 10px;
}

.info-close {
	border: none;
	background: transparent;
	color: #94a3b8;
	font-size: 20px;
	line-height: 1;
	cursor: pointer;
}

.info-panel p {
	margin: 10px 0 0;
	font-size: 12px;
	line-height: 1.7;
	color: #aeb9c9;
}

.info-price {
	margin-top: 8px;
	font-size: 18px;
	font-weight: 700;
	color: #fbbf24;
}

.info-actions {
	display: flex;
	align-items: center;
	gap: 8px;
	margin-top: 12px;
}

.street-foot {
	padding: 10px 20px 13px;
	font-size: 11px;
	line-height: 1.6;
	color: var(--text-muted);
	border-top: 1px solid var(--border-light);
}

.street-error {
	position: absolute;
	inset: 0;
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 24px;
	background: rgba(15, 23, 42, 0.94);
	color: #fca5a5;
	font-size: 13px;
	text-align: center;
}

.panel-enter-active,
.panel-leave-active {
	transition: opacity 0.2s ease, transform 0.2s ease;
}

.panel-enter-from,
.panel-leave-to {
	opacity: 0;
	transform: translateY(8px);
}
</style>
