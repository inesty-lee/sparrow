<template>
	<div class="three-card">
		<div v-if="showHead" class="three-head">
			<div>
				<h3>{{ title }}</h3>
				<p>{{ desc }}</p>
			</div>
			<span class="three-hint">拖拽旋转 · 滚轮缩放</span>
		</div>
		<div ref="container" class="three-stage" :style="{ height: height + 'px' }">
			<div v-if="error" class="three-error">{{ error }}</div>
		</div>
	</div>
</template>

<script>
import { markRaw } from 'vue'
import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'
import { RoomEnvironment } from 'three/examples/jsm/environments/RoomEnvironment.js'

export default {
	name: 'ThreeScene',
	props: {
		type: {
			type: String,
			default: 'cube'
		},
		title: {
			type: String,
			default: 'Three.js Demo'
		},
		desc: {
			type: String,
			default: ''
		},
		height: {
			type: Number,
			default: 320
		},
		showHead: {
			type: Boolean,
			default: true
		}
	},
	data() {
		return {
			error: '',
			renderer: null,
			scene: null,
			camera: null,
			controls: null,
			clock: null,
			animationId: null,
			resizeObserver: null,
			updateScene: null,
			envTexture: null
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
				this.renderer = markRaw(new THREE.WebGLRenderer({ antialias: true, alpha: true }))
				this.renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2))
				this.renderer.setSize(width, height)
				this.renderer.outputColorSpace = THREE.SRGBColorSpace
				this.renderer.toneMapping = THREE.ACESFilmicToneMapping
				this.renderer.toneMappingExposure = 1.15
				this.renderer.domElement.className = 'three-canvas'
				container.appendChild(this.renderer.domElement)

				this.scene = markRaw(new THREE.Scene())
				this.camera = markRaw(new THREE.PerspectiveCamera(45, width / height, 0.1, 100))
				this.controls = markRaw(new OrbitControls(this.camera, this.renderer.domElement))
				this.controls.enableDamping = true
				this.controls.dampingFactor = 0.06
				this.controls.enablePan = false

				this.buildScene()
				this.clock = markRaw(new THREE.Clock())
				this.resizeObserver = markRaw(new ResizeObserver(() => this.resize()))
				this.resizeObserver.observe(container)
				this.animate()
			} catch (e) {
				console.error('Three.js 初始化失败', e)
				this.error = '当前浏览器无法初始化 WebGL，请更换浏览器或开启硬件加速'
			}
		},
		buildScene() {
			if (this.type === 'particles') {
				this.buildParticles()
			} else if (this.type === 'torus') {
				this.buildTorus()
			} else {
				this.buildCube()
			}
		},
		addBaseLights() {
			const hemisphere = new THREE.HemisphereLight(0xbfd4ff, 0x1e293b, 1.2)
			this.scene.add(hemisphere)

			const keyLight = new THREE.DirectionalLight(0xffffff, 2.6)
			keyLight.position.set(4, 6, 6)
			this.scene.add(keyLight)

			const fillLight = new THREE.PointLight(0x6366f1, 22, 30)
			fillLight.position.set(-4, 2, 4)
			this.scene.add(fillLight)
		},
		buildCube() {
			this.addBaseLights()
			this.camera.position.set(3.4, 2.6, 4.2)
			this.controls.target.set(0, 0, 0)
			this.controls.minDistance = 3
			this.controls.maxDistance = 12
			this.controls.autoRotate = true
			this.controls.autoRotateSpeed = 0.9

			const geometry = new THREE.BoxGeometry(1.6, 1.6, 1.6)
			const material = new THREE.MeshStandardMaterial({
				color: 0x6366f1,
				metalness: 0.6,
				roughness: 0.22
			})
			const cube = new THREE.Mesh(geometry, material)
			this.scene.add(cube)

			const edges = new THREE.LineSegments(
				new THREE.EdgesGeometry(geometry),
				new THREE.LineBasicMaterial({ color: 0xc7d2fe, transparent: true, opacity: 0.7 })
			)
			cube.add(edges)

			const grid = new THREE.GridHelper(12, 24, 0x64748b, 0x334155)
			grid.position.y = -1.3
			grid.material.transparent = true
			grid.material.opacity = 0.45
			this.scene.add(grid)

			this.updateScene = (delta) => {
				cube.rotation.x += delta * 0.28
				cube.rotation.y += delta * 0.46
			}
		},
		buildParticles() {
			this.camera.position.set(0, 0, 10)
			this.controls.target.set(0, 0, 0)
			this.controls.minDistance = 5
			this.controls.maxDistance = 18
			this.controls.autoRotate = true
			this.controls.autoRotateSpeed = 0.35

			const count = 4500
			const positions = new Float32Array(count * 3)
			const colors = new Float32Array(count * 3)
			const color = new THREE.Color()
			for (let i = 0; i < count; i++) {
				const radius = 2.2 + Math.random() * 3.8
				const theta = Math.random() * Math.PI * 2
				const phi = Math.acos(2 * Math.random() - 1)
				const index = i * 3
				positions[index] = radius * Math.sin(phi) * Math.cos(theta)
				positions[index + 1] = radius * Math.cos(phi) * 0.7
				positions[index + 2] = radius * Math.sin(phi) * Math.sin(theta)
				color.setHSL(0.56 + Math.random() * 0.2, 0.85, 0.55 + Math.random() * 0.18)
				colors[index] = color.r
				colors[index + 1] = color.g
				colors[index + 2] = color.b
			}
			const geometry = new THREE.BufferGeometry()
			geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
			geometry.setAttribute('color', new THREE.BufferAttribute(colors, 3))
			const material = new THREE.PointsMaterial({
				size: 0.045,
				vertexColors: true,
				transparent: true,
				opacity: 0.95,
				depthWrite: false,
				blending: THREE.AdditiveBlending
			})
			const particles = new THREE.Points(geometry, material)
			this.scene.add(particles)

			this.updateScene = (delta, elapsed) => {
				particles.rotation.y += delta * 0.06
				particles.rotation.x = Math.sin(elapsed * 0.16) * 0.16
			}
		},
		buildTorus() {
			this.addBaseLights()
			this.camera.position.set(0, 1.5, 4.8)
			this.controls.target.set(0, 0, 0)
			this.controls.minDistance = 3
			this.controls.maxDistance = 9
			this.controls.autoRotate = true
			this.controls.autoRotateSpeed = 0.7

			const pmrem = new THREE.PMREMGenerator(this.renderer)
			const envTexture = pmrem.fromScene(new RoomEnvironment(this.renderer), 0.04).texture
			this.envTexture = markRaw(envTexture)
			this.scene.environment = envTexture
			pmrem.dispose()

			const geometry = new THREE.TorusKnotGeometry(1.05, 0.32, 240, 36)
			const material = new THREE.MeshPhysicalMaterial({
				color: 0x8b5cf6,
				metalness: 0.9,
				roughness: 0.14,
				clearcoat: 1,
				clearcoatRoughness: 0.1
			})
			const knot = new THREE.Mesh(geometry, material)
			knot.position.y = 0.1
			this.scene.add(knot)

			const floorGeometry = new THREE.CircleGeometry(3.2, 64)
			const floorMaterial = new THREE.MeshStandardMaterial({
				color: 0x0f172a,
				metalness: 0.7,
				roughness: 0.35
			})
			const floor = new THREE.Mesh(floorGeometry, floorMaterial)
			floor.rotation.x = -Math.PI / 2
			floor.position.y = -1.35
			this.scene.add(floor)

			this.updateScene = (delta, elapsed) => {
				knot.rotation.y += delta * 0.42
				knot.rotation.x += delta * 0.12
				knot.position.y = 0.1 + Math.sin(elapsed * 0.9) * 0.12
			}
		},
		animate() {
			this.animationId = requestAnimationFrame(this.animate)
			const delta = this.clock.getDelta()
			const elapsed = this.clock.elapsedTime
			if (this.updateScene) {
				this.updateScene(delta, elapsed)
			}
			this.controls.update()
			this.renderer.render(this.scene, this.camera)
		},
		resize() {
			const container = this.$refs.container
			if (!container || !this.renderer || !this.camera) return
			const width = container.clientWidth
			const height = container.clientHeight
			if (width === 0 || height === 0) return
			this.camera.aspect = width / height
			this.camera.updateProjectionMatrix()
			this.renderer.setSize(width, height)
		},
		dispose() {
			if (this.animationId) {
				cancelAnimationFrame(this.animationId)
				this.animationId = null
			}
			if (this.resizeObserver) {
				this.resizeObserver.disconnect()
				this.resizeObserver = null
			}
			if (this.controls) {
				this.controls.dispose()
				this.controls = null
			}
			if (this.scene) {
				this.scene.traverse(object => {
					if (object.geometry) {
						object.geometry.dispose()
					}
					const materials = Array.isArray(object.material) ? object.material : [object.material]
					materials.forEach(material => {
						if (!material) return
						Object.values(material).forEach(value => {
							if (value && value.isTexture) {
								value.dispose()
							}
						})
						material.dispose()
					})
				})
				this.scene.clear()
				this.scene = null
			}
			if (this.envTexture) {
				this.envTexture.dispose()
				this.envTexture = null
			}
			if (this.renderer) {
				const canvas = this.renderer.domElement
				this.renderer.dispose()
				this.renderer.forceContextLoss()
				if (canvas && canvas.parentNode) {
					canvas.parentNode.removeChild(canvas)
				}
				this.renderer = null
			}
		}
	}
}
</script>

<style scoped>
.three-card {
	overflow: hidden;
	background: var(--bg-surface);
	border: 1px solid var(--border-light);
	border-radius: var(--radius-lg);
}

.three-head {
	display: flex;
	align-items: flex-start;
	justify-content: space-between;
	gap: 12px;
	padding: 16px 18px 14px;
}

.three-head h3 {
	margin: 0 0 4px;
	font-size: 15px;
	font-weight: 600;
	color: var(--text-primary);
}

.three-head p {
	margin: 0;
	font-size: 12px;
	line-height: 1.6;
	color: var(--text-muted);
}

.three-hint {
	flex-shrink: 0;
	font-size: 11px;
	color: var(--text-muted);
	white-space: nowrap;
}

.three-stage {
	position: relative;
	cursor: grab;
	background:
		radial-gradient(circle at 50% 32%, rgba(71, 85, 105, 0.45) 0%, rgba(2, 6, 23, 0.05) 55%),
		linear-gradient(135deg, #0f172a 0%, #111827 52%, #1e1b4b 100%);
}

.three-stage:active {
	cursor: grabbing;
}

.three-stage :deep(.three-canvas) {
	display: block;
	width: 100%;
	height: 100%;
}

.three-error {
	position: absolute;
	inset: 0;
	display: flex;
	align-items: center;
	justify-content: center;
	padding: 24px;
	text-align: center;
	font-size: 13px;
	color: #fca5a5;
	background: rgba(15, 23, 42, 0.9);
}
</style>
