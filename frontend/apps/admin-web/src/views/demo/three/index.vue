<template>
	<div class="three-page">
		<div class="page-head">
			<div>
				<h2>Three.js 实验室</h2>
				<p>点击任意示例进入全屏交互。街区支持白天/夜晚切换、物体点击说明和进入商铺。</p>
			</div>
			<el-tag type="primary" effect="plain" round>three.js r160</el-tag>
		</div>

		<div class="gallery-title">
			<span>示例列表</span>
			<em>{{ demos.length }} 个场景</em>
		</div>

		<div class="demo-gallery">
			<div class="demo-card" v-for="demo in demos" :key="demo.id" @click="openDemo(demo)">
				<div class="demo-cover" :class="demo.cover">
					<div class="cover-grid"></div>
					<el-icon class="cover-icon">
						<component :is="demo.icon"/>
					</el-icon>
					<span class="cover-tag">{{ demo.tag }}</span>
					<span class="cover-enter">点击进入</span>
				</div>
				<div class="demo-copy">
					<h3>{{ demo.title }}</h3>
					<p>{{ demo.desc }}</p>
				</div>
			</div>
		</div>

		<div class="page-tip">
			<el-icon><el-icon-info-filled/></el-icon>
			<span>每次只挂载一个 3D 场景，关闭全屏时自动释放几何体、材质、纹理和 WebGL 上下文。</span>
		</div>
	</div>

	<teleport to="body">
		<div v-if="activeDemo" ref="overlay" class="demo-overlay">
			<div class="overlay-bar">
				<div class="overlay-title">
					<div class="overlay-title-row">
						<h3>{{ activeDemo.title }}</h3>
						<span class="overlay-tag">{{ activeDemo.tag }}</span>
					</div>
					<p>{{ activeDemo.desc }}</p>
				</div>
				<div class="overlay-actions">
					<el-button size="small" @click="toggleFullscreen">
						{{ isFullscreen ? '退出全屏' : '全屏' }}
					</el-button>
					<el-button size="small" type="primary" @click="closeDemo">关闭</el-button>
				</div>
			</div>
			<div class="overlay-body">
				<street-scene
					v-if="activeDemo.type === 'street'"
					:height="demoHeight"
					:show-head="false"/>
				<three-scene
					v-else
					:type="activeDemo.type"
					:title="activeDemo.title"
					:desc="activeDemo.desc"
					:height="demoHeight"
					:show-head="false"/>
			</div>
		</div>
	</teleport>
</template>

<script>
import ThreeScene from './components/ThreeScene.vue'
import StreetScene from './components/StreetScene.vue'

export default {
	name: 'ThreeDemo',
	components: { ThreeScene, StreetScene },
	data() {
		return {
			demos: [
				{
					id: 'street',
					type: 'street',
					title: '街区漫游',
					desc: '可交互街区：商铺、车辆、行人、路灯和交通设施，点击商铺还能进入店内。',
					tag: '进阶 · 可交互',
					icon: 'el-icon-location-filled',
					cover: 'cover-street'
				},
				{
					id: 'cube',
					type: 'cube',
					title: '旋转立方体',
					desc: '基础几何体、线框边缘、网格地面与轨道控制。',
					tag: '基础',
					icon: 'el-icon-box',
					cover: 'cover-cube'
				},
				{
					id: 'particles',
					type: 'particles',
					title: '粒子星系',
					desc: 'BufferGeometry 粒子、顶点颜色与加色混合。',
					tag: '粒子',
					icon: 'el-icon-magic-stick',
					cover: 'cover-particles'
				},
				{
					id: 'torus',
					type: 'torus',
					title: '金属环面结',
					desc: 'TorusKnot、物理材质与室内环境反射。',
					tag: '材质',
					icon: 'el-icon-coin',
					cover: 'cover-torus'
				}
			],
			activeDemo: null,
			isFullscreen: false,
			viewportHeight: window.innerHeight,
			previousOverflow: ''
		}
	},
	computed: {
		demoHeight() {
			return Math.max(320, this.viewportHeight - 100)
		}
	},
	mounted() {
		this.onResize = () => {
			this.viewportHeight = window.innerHeight
		}
		this.onFullscreenChange = () => {
			this.isFullscreen = !!document.fullscreenElement
		}
		this.onKeydown = (event) => {
			if (event.key === 'Escape' && this.activeDemo && !document.fullscreenElement) {
				this.closeDemo()
			}
		}
		window.addEventListener('resize', this.onResize)
		document.addEventListener('fullscreenchange', this.onFullscreenChange)
		document.addEventListener('keydown', this.onKeydown)
	},
	beforeUnmount() {
		window.removeEventListener('resize', this.onResize)
		document.removeEventListener('fullscreenchange', this.onFullscreenChange)
		document.removeEventListener('keydown', this.onKeydown)
		if (this.activeDemo) this.closeDemo()
	},
	methods: {
		openDemo(demo) {
			this.activeDemo = demo
			this.isFullscreen = false
			this.previousOverflow = document.body.style.overflow
			document.body.style.overflow = 'hidden'
		},
		closeDemo() {
			if (document.fullscreenElement) {
				document.exitFullscreen().catch(() => {})
			}
			this.activeDemo = null
			this.isFullscreen = false
			document.body.style.overflow = this.previousOverflow || ''
		},
		toggleFullscreen() {
			if (!this.$refs.overlay) return
			if (document.fullscreenElement) {
				document.exitFullscreen().catch(() => {})
				return
			}
			if (this.$refs.overlay.requestFullscreen) {
				this.$refs.overlay.requestFullscreen().catch(() => {})
			}
		}
	}
}
</script>

<style scoped>
.three-page {
	padding: 4px;
}

.page-head {
	display: flex;
	align-items: flex-start;
	justify-content: space-between;
	gap: 20px;
	margin-bottom: 18px;
}

.page-head h2 {
	margin: 0 0 6px;
	font-size: 20px;
	font-weight: 700;
	color: var(--text-primary);
}

.page-head p {
	margin: 0;
	max-width: 820px;
	font-size: 13px;
	line-height: 1.7;
	color: var(--text-muted);
}

.gallery-title {
	display: flex;
	align-items: baseline;
	gap: 10px;
	margin: 6px 0 12px;
}

.gallery-title span {
	font-size: 15px;
	font-weight: 700;
	color: var(--text-primary);
}

.gallery-title em {
	font-style: normal;
	font-size: 12px;
	color: var(--text-muted);
}

.demo-gallery {
	display: grid;
	grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
	gap: 16px;
}

.demo-card {
	overflow: hidden;
	background: var(--bg-surface);
	border: 1px solid var(--border-light);
	border-radius: var(--radius-lg);
	cursor: pointer;
	transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.25s ease;
}

.demo-card:hover {
	transform: translateY(-4px);
	border-color: rgba(99, 102, 241, 0.45);
	box-shadow: 0 16px 38px rgba(15, 23, 42, 0.18);
}

.demo-cover {
	position: relative;
	height: 160px;
	overflow: hidden;
	display: flex;
	align-items: center;
	justify-content: center;
}

.cover-grid {
	position: absolute;
	inset: 0;
	background-image:
		linear-gradient(rgba(255, 255, 255, 0.12) 1px, transparent 1px),
		linear-gradient(90deg, rgba(255, 255, 255, 0.12) 1px, transparent 1px);
	background-size: 28px 28px;
	mask-image: linear-gradient(to bottom, rgba(0, 0, 0, 0.85), transparent);
}

.cover-street {
	background:
		radial-gradient(circle at 20% 20%, rgba(56, 189, 248, 0.4), transparent 38%),
		linear-gradient(135deg, #0f172a 0%, #1e293b 48%, #0369a1 100%);
}

.cover-cube {
	background:
		radial-gradient(circle at 70% 25%, rgba(196, 181, 253, 0.55), transparent 42%),
		linear-gradient(135deg, #1e1b4b 0%, #4f46e5 55%, #c084fc 100%);
}

.cover-particles {
	background:
		radial-gradient(circle at 25% 35%, rgba(34, 211, 238, 0.55), transparent 34%),
		linear-gradient(135deg, #020617 0%, #0f766e 55%, #22d3ee 100%);
}

.cover-torus {
	background:
		radial-gradient(circle at 70% 30%, rgba(251, 191, 36, 0.45), transparent 38%),
		linear-gradient(135deg, #2e1065 0%, #9d174d 55%, #f59e0b 100%);
}

.cover-icon {
	position: relative;
	z-index: 1;
	font-size: 58px;
	color: rgba(255, 255, 255, 0.9);
	filter: drop-shadow(0 10px 18px rgba(0, 0, 0, 0.35));
}

.cover-tag {
	position: absolute;
	top: 12px;
	left: 12px;
	padding: 3px 8px;
	border: 1px solid rgba(255, 255, 255, 0.24);
	border-radius: 999px;
	background: rgba(2, 6, 23, 0.42);
	color: rgba(255, 255, 255, 0.92);
	font-size: 10px;
}

.cover-enter {
	position: absolute;
	right: 12px;
	bottom: 12px;
	padding: 5px 9px;
	border-radius: 999px;
	background: rgba(255, 255, 255, 0.9);
	color: #0f172a;
	font-size: 11px;
	font-weight: 600;
	opacity: 0.9;
	transition: transform 0.2s ease;
}

.demo-card:hover .cover-enter {
	transform: translateX(2px);
}

.demo-copy {
	padding: 14px 16px 16px;
}

.demo-copy h3 {
	margin: 0 0 5px;
	font-size: 15px;
	font-weight: 600;
	color: var(--text-primary);
}

.demo-copy p {
	margin: 0;
	font-size: 12px;
	line-height: 1.65;
	color: var(--text-muted);
}

.page-tip {
	display: flex;
	align-items: center;
	gap: 8px;
	margin-top: 16px;
	padding: 12px 14px;
	border: 1px solid var(--border-light);
	border-radius: var(--radius-md);
	background: var(--bg-muted);
	font-size: 12px;
	color: var(--text-muted);
}

.demo-overlay {
	position: fixed;
	inset: 0;
	z-index: 4000;
	display: flex;
	flex-direction: column;
	background: #070b14;
}

.overlay-bar {
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 20px;
	padding: 12px 18px;
	border-bottom: 1px solid rgba(148, 163, 184, 0.16);
	background: rgba(15, 23, 42, 0.96);
	color: #e2e8f0;
}

.overlay-title {
	min-width: 0;
}

.overlay-title-row {
	display: flex;
	align-items: center;
	gap: 10px;
}

.overlay-title h3 {
	margin: 0;
	font-size: 16px;
	font-weight: 600;
	color: #f8fafc;
}

.overlay-title p {
	margin: 4px 0 0;
	font-size: 12px;
	color: #94a3b8;
}

.overlay-tag {
	padding: 2px 8px;
	border-radius: 999px;
	background: rgba(56, 189, 248, 0.14);
	color: #7dd3fc;
	font-size: 10px;
}

.overlay-actions {
	display: flex;
	flex-shrink: 0;
	gap: 8px;
}

.overlay-body {
	flex: 1;
	min-height: 0;
	padding: 12px 16px 16px;
	overflow: hidden;
}

.overlay-body :deep(.street-card),
.overlay-body :deep(.three-card) {
	height: 100%;
	border-color: rgba(148, 163, 184, 0.16);
	border-radius: 12px;
}

.overlay-body :deep(.street-stage),
.overlay-body :deep(.three-stage) {
	border-radius: 12px;
}

@media (max-width: 768px) {
	.overlay-bar {
		align-items: flex-start;
		padding: 10px 12px;
	}

	.overlay-title p {
		display: none;
	}

	.overlay-body {
		padding: 8px;
	}
}
</style>
