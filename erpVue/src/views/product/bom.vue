<template>
  <div class="bom-dashboard">
    <!-- 头部 -->
    <AppHeader
      title="BOM 物料清单"
      subtitle="产品结构 · 物料消耗 · 制作工艺"
      :icon="Box"
      :loading="loading"
      loading-text="同步中…"
    />

    <!-- 统计卡片 -->
    <StatCardsGrid :cards="statCards" />

    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="tool-row">
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增BOM</el-button>
        <el-button-group class="view-toggle">
          <el-button
            :type="viewMode === 'tree' ? 'primary' : ''"
            size="default"
            @click="viewMode = 'tree'"
          >
            <el-icon><List /></el-icon> 图形化
          </el-button>
          <el-button
            :type="viewMode === 'flat' ? 'primary' : ''"
            size="default"
            @click="viewMode = 'flat'"
          >
            <el-icon><Grid /></el-icon> 平铺
          </el-button>
        </el-button-group>
        <template v-if="viewMode === 'tree'">
          <el-button size="small" @click="expandAllNodes" :icon="Expand"> 全部展开 </el-button>
          <el-button size="small" @click="collapseAllNodes" :icon="Fold"> 全部折叠 </el-button>
          <el-button size="small" @click="fitTreeView" :icon="Expand"> 适应视图 </el-button>
        </template>
        <span class="record-count">
          <el-icon><Document /></el-icon> {{ flatFilteredData.length }} 条记录
        </span>
      </div>
      <div class="tool-row">
        <el-input
          v-model="searchQuery"
          placeholder="搜索产品、物料或工艺…"
          clearable
          :prefix-icon="Search"
          class="search-input"
        />
        <el-select
          v-model="filterProductClass"
          placeholder="产品分类"
          clearable
          class="filter-select"
        >
          <el-option v-for="item in productClassOptions" :key="item" :label="item" :value="item" />
        </el-select>
        <el-select v-model="filterProcess" placeholder="制作工艺" clearable class="filter-select">
          <el-option v-for="item in processOptions" :key="item" :label="item" :value="item" />
        </el-select>
      </div>
    </div>

    <!-- 内容区域 -->
    <div class="table-container">
      <div v-show="viewMode === 'tree'" ref="treeContainerRef" class="d3-tree-container">
        <svg ref="treeSvgRef" class="d3-tree-svg"></svg>
      </div>

      <el-table
        v-if="viewMode === 'flat'"
        :data="flatFilteredData"
        row-key="id"
        border
        stripe
        highlight-current-row
        class="bom-flat-table"
      >
        <el-table-column label="产品编码" prop="productCode" width="130" sortable />
        <el-table-column label="产品名称" prop="productName" min-width="150" sortable />
        <el-table-column label="产品分类" prop="productClass" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="categoryTagType(row.productClass)" effect="light" size="small" round>
              {{ row.productClass }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="物料编码" prop="materialCode" width="130" sortable />
        <el-table-column label="物料名称" prop="materialName" min-width="150" sortable />
        <el-table-column
          label="物料规格"
          prop="materialSpecification"
          min-width="140"
          show-overflow-tooltip
        />
        <el-table-column label="物料分类" prop="materialClass" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="categoryTagType(row.materialClass)" effect="light" size="small" round>
              {{ row.materialClass }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="消耗用量" width="90" align="center" sortable prop="quantity">
          <template #default="{ row }">
            <span class="usage-value">{{ row.quantity }}</span>
            <span class="usage-unit">{{ row.quantityUnit }}</span>
          </template>
        </el-table-column>
        <el-table-column label="产出数量" width="90" align="center" sortable prop="output">
          <template #default="{ row }">
            <span class="output-value">{{ row.output }}</span>
            <span class="usage-unit">{{ row.outputUnit }}</span>
          </template>
        </el-table-column>
        <el-table-column
          label="制作工艺"
          prop="equipmentName"
          min-width="130"
          show-overflow-tooltip
        >
          <template #default="{ row }">
            <span v-if="row.equipmentName" class="process-text">
              <el-icon style="margin-right: 4px"><Cpu /></el-icon>{{ row.equipmentName }}
            </span>
            <span v-else class="text-muted">外购/外协</span>
          </template>
        </el-table-column>
        <el-table-column label="版本" prop="version" width="80" align="center">
          <template #default="{ row }">
            <span class="version-text">v{{ row.version }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.is_active === 1" type="success" size="small" effect="plain"
              >已启用</el-tag
            >
            <el-tag v-else type="info" size="small" effect="plain">未启用</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 底部信息 -->
    <footer class="app-footer">
      <span>
        <el-icon><InfoFilled /></el-icon>
        成品 {{ topProductCount }} · 半成品 {{ semiProductCount }} · 物料 {{ materialCount }} · 工艺
        {{ processOptions.length }}
      </span>
      <span class="update-time">最近更新 {{ lastUpdate }}</span>
    </footer>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
      <el-form :model="form" label-width="100px">
        <el-form-item label="父件" prop="parentItemId">
          <el-select
            v-model="form.parentItemId"
            placeholder="请选择父件（成品/半成品）"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="item in itemOptions"
              :key="item.itemId"
              :label="`${item.itemName} (${item.itemCode})`"
              :value="item.itemId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="子件" prop="childItemId">
          <el-select
            v-model="form.childItemId"
            placeholder="请选择子件（物料）"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="item in itemOptions"
              :key="item.itemId"
              :label="`${item.itemName} (${item.itemCode})`"
              :value="item.itemId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="工艺" prop="peId">
          <el-select
            v-model="form.peId"
            placeholder="请选择工艺（可留空）"
            filterable
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="eq in equipmentOptions"
              :key="eq.equipmentId"
              :label="`${eq.equipmentName} (${eq.equipmentCode || ''})`"
              :value="eq.equipmentId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="子件用量">
          <el-input-number
            v-model="form.quantity"
            :precision="4"
            :min="0"
            controls-position="right"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="产出量">
          <el-input-number
            v-model="form.output"
            :precision="4"
            :min="0"
            controls-position="right"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="版本">
          <el-input v-model="form.version" placeholder="如 1.0" />
        </el-form-item>
        <el-form-item label="启用状态">
          <el-switch v-model="form.isActive" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitBomForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import {
  Box,
  SetUp,
  Goods,
  Search,
  Document,
  InfoFilled,
  Cpu,
  Plus,
  List,
  Grid,
  Expand,
  Fold,
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as d3 from 'd3'

import AppHeader from '@/components/AppHeader.vue'
import StatCardsGrid from '@/components/StatCardsGrid.vue'
import { getBomList, addBom, updateBom, deleteBom } from '@/api/bom'
import { getItemList } from '@/api/items'
import { getEquipmentList } from '@/api/productionEquipment'

// ──── 工具函数 ────

function categoryTagType(cat) {
  const map = { 电子产品: '', 合金零件: 'warning', 塑胶: 'success', 钢材: 'info', 纸类: 'danger' }
  return map[cat] || 'info'
}

// 共享搜索/筛选逻辑
function applyFilters(data, query, productClass, process) {
  const q = query.toLowerCase()
  let result = data
  if (q) {
    result = result.filter(
      (d) =>
        d.productCode?.toLowerCase().includes(q) ||
        d.productName?.toLowerCase().includes(q) ||
        d.materialCode?.toLowerCase().includes(q) ||
        d.materialName?.toLowerCase().includes(q) ||
        d.equipmentName?.toLowerCase().includes(q),
    )
  }
  if (productClass) result = result.filter((d) => d.productClass === productClass)
  if (process) result = result.filter((d) => d.equipmentName === process)
  return result
}

// ──── 状态 ────

const loading = ref(false)
const rawData = ref([])
const searchQuery = ref('')
const filterProductClass = ref('')
const filterProcess = ref('')
const viewMode = ref('tree')
const lastUpdate = ref('—')

// ──── D3 树引用 ────
const treeContainerRef = ref(null)
const treeSvgRef = ref(null)
let d3Zoom = null
const expandedSet = ref(new Set())
const firstRenderDone = ref(false)

// ──── 数据计算 ────

const filteredRaw = computed(() =>
  applyFilters(rawData.value, searchQuery.value, filterProductClass.value, filterProcess.value),
)

const flatFilteredData = computed(() =>
  filteredRaw.value.map((d, i) => ({ ...d, id: 'flat-' + i })),
)

const productBomMap = computed(() => {
  const map = {}
  filteredRaw.value.forEach((row) => {
    const key = row.productCode
    if (!map[key]) {
      map[key] = {
        productCode: row.productCode,
        productName: row.productName,
        productSpec: row.productSpecification,
        productClass: row.productClass,
        version: row.version,
        equipmentName: row.equipmentName,
        output: row.output,
        outputUnit: row.outputUnit,
        materials: [],
      }
    }
    if (!map[key].materials.some((m) => m.materialCode === row.materialCode)) {
      map[key].materials.push({
        bomId: row.bomId,
        parentItemId: row.parentItemId,
        childItemId: row.childItemId,
        peId: row.peId,
        materialCode: row.materialCode,
        materialName: row.materialName,
        materialSpec: row.materialSpecification,
        materialClass: row.materialClass,
        quantity: row.quantity,
        quantityUnit: row.quantityUnit,
        equipmentName: row.equipmentName,
        is_active: row.is_active,
      })
    }
  })
  return map
})

const productClassOptions = computed(() => [...new Set(rawData.value.map((d) => d.productClass))])
const processOptions = computed(() => [
  ...new Set(rawData.value.map((d) => d.equipmentName).filter(Boolean)),
])

const topProductCodes = computed(() => {
  const bom = productBomMap.value
  const allCodes = Object.keys(bom)
  const usedAsMaterial = new Set()
  allCodes.forEach((code) => bom[code].materials.forEach((m) => usedAsMaterial.add(m.materialCode)))
  return allCodes.filter((code) => !usedAsMaterial.has(code))
})

// ──── D3 树数据 ────

function countSubtree(bom, code, depth = 0) {
  if (!bom[code] || depth > 4) return { materials: 0, processes: new Set() }
  const procs = new Set()
  let total = bom[code].materials.length
  bom[code].materials.forEach((m) => {
    if (m.equipmentName) procs.add(m.equipmentName)
    if (Object.keys(bom).includes(m.materialCode)) {
      const sub = countSubtree(bom, m.materialCode, depth + 1)
      total += sub.materials
      sub.processes.forEach((p) => procs.add(p))
    }
  })
  return { materials: total, processes: procs }
}

const filteredTreeData = computed(() => {
  const bom = productBomMap.value
  const tops = topProductCodes.value

  function buildMaterialNode(mat, depth) {
    const isSemi = Object.keys(bom).includes(mat.materialCode) && depth < 4
    const nodeId = `m-${mat.materialCode}-${depth}-${Math.random().toString(36).slice(2, 6)}`
    const node = {
      id: nodeId,
      nodeType: isSemi ? 'semi' : 'material',
      code: mat.materialCode,
      name: mat.materialName,
      spec: mat.materialSpec,
      category: mat.materialClass,
      quantity: mat.quantity,
      quantityUnit: mat.quantityUnit,
      output: isSemi ? bom[mat.materialCode]?.output : undefined,
      outputUnit: isSemi ? bom[mat.materialCode]?.outputUnit : undefined,
      process: isSemi ? bom[mat.materialCode]?.equipmentName : mat.equipmentName,
      version: isSemi ? bom[mat.materialCode]?.version : undefined,
      bomId: mat.bomId,
      parentItemId: mat.parentItemId,
      childItemId: mat.childItemId,
      peId: mat.peId,
      active: mat.is_active,
      depth,
      children: [],
    }
    if (isSemi && bom[mat.materialCode]) {
      const bm = bom[mat.materialCode]
      node.children = bm.materials.map((sub) => buildMaterialNode(sub, depth + 1))
      node.process = bm.equipmentName || node.process
      node.output = bm.output !== undefined ? bm.output : node.output
      node.outputUnit = bm.outputUnit || node.outputUnit
      node.version = bm.version || node.version
    }
    return node
  }

  return tops.map((code) => {
    const info = bom[code]
    const children = info.materials.map((m) => buildMaterialNode(m, 1))
    const subtree = countSubtree(bom, code)
    const processArr = [...subtree.processes]
    return {
      id: `p-${code}`,
      nodeType: 'product',
      code: info.productCode,
      name: info.productName,
      spec: info.productSpec,
      category: info.productClass,
      quantity: info.materials.length,
      quantityUnit: '种',
      output: info.output,
      outputUnit: info.outputUnit,
      process: info.equipmentName,
      version: info.version,
      active: 1,
      depth: 0,
      children,
      bomId: null,
      parentItemId: null,
      childItemId: null,
      peId: null,
      totalChildren: subtree.materials,
      totalMaterials: children.length,
      totalProcesses: processArr.length,
      processList: processArr.join(' · '),
    }
  })
})

// ──── D3 树渲染 ──── 终极稳定版（永远居左、不越界）
const NODE_W = 130,
  NODE_H = 58,
  H_GAP = 50,
  V_GAP = 20

function renderTree() {
  const svgEl = treeSvgRef.value
  const containerEl = treeContainerRef.value
  if (!svgEl || !containerEl) return

  const data = filteredTreeData.value
  if (!data || data.length === 0) return

  const svg = d3.select(svgEl)
  svg.selectAll('*').remove()

  const g = svg.append('g').attr('class', 'tree-group')

  // 缩放配置
  d3Zoom = d3
    .zoom()
    .scaleExtent([0.1, 4])
    .on('zoom', (event) => g.attr('transform', event.transform))

  svg.call(d3Zoom).on('dblclick.zoom', null)

  // 构建树
  const root = d3.hierarchy(
    { id: '__root__', nodeType: 'root', name: '根', children: data },
    (d) => d.children,
  )

  // 首次渲染时默认全部展开
  if (!firstRenderDone.value) {
    firstRenderDone.value = true
    root.each((d) => {
      if (d.data.id !== '__root__') expandedSet.value.add(d.data.id)
    })
  }

  // ☆ 先计算完全展开时的全局边界（用于 viewBox 固定尺寸）
  const fullRoot = d3.hierarchy(
    { id: '__root__', nodeType: 'root', name: '根', children: data },
    (d) => d.children,
  )
  d3
    .tree()
    .nodeSize([NODE_H + V_GAP, NODE_W + H_GAP])
    .separation((a, b) => (a.parent === b.parent ? 1 : 1.2))(fullRoot)

  let fMinX = Infinity, fMaxX = -Infinity
  let fMinY = Infinity, fMaxY = -Infinity
  fullRoot.each((d) => {
    fMinX = Math.min(fMinX, d.x)
    fMaxX = Math.max(fMaxX, d.x)
    fMinY = Math.min(fMinY, d.y)
    fMaxY = Math.max(fMaxY, d.y)
  })

  const PAD = 10
  const fullSvgW = fMaxY - fMinY + NODE_W + PAD * 2
  const fullSvgH = fMaxX - fMinX + PAD * 2

  // 应用展开折叠（基于当前 expandedSet）
  root.children?.forEach(function applyExpansion(node) {
    if (node.data.id === '__root__') return
    if (!expandedSet.value.has(node.data.id) && node.children) {
      node._children = node.children
      node.children = null
    }
    if (node.children) node.children.forEach(applyExpansion)
  })

  // 树布局（水平）- 基于当前可见节点
  d3
    .tree()
    .nodeSize([NODE_H + V_GAP, NODE_W + H_GAP])
    .separation((a, b) => (a.parent === b.parent ? 1 : 1.2))(root)

  // 计算当前可见树的左上角边界（用于 g 偏移）
  let cMinX = Infinity, cMinY = Infinity
  root.each((d) => {
    cMinX = Math.min(cMinX, d.x)
    cMinY = Math.min(cMinY, d.y)
  })

  // ★ 始终保持 viewBox 为完全展开的尺寸，不随折叠变化
  svg.attr('viewBox', `0 0 ${fullSvgW} ${fullSvgH}`)

  // g 偏移使当前可见内容在 viewBox 中从左上开始
  const tx = PAD - cMinY
  const ty = PAD - cMinX
  g.attr('transform', `translate(${tx}, ${ty})`)

  // ── 连线 ───────────────────────────────
  g.append('g')
    .selectAll('path')
    .data(root.links())
    .join('path')
    .attr('d', (d) => {
      const sx = d.source.y + NODE_W, sy = d.source.x
      const tx = d.target.y, ty = d.target.x
      const cx1 = sx + (tx - sx) * 0.5
      const cx2 = tx - (tx - sx) * 0.5
      return `M${sx},${sy} C${cx1},${sy} ${cx2},${ty} ${tx},${ty}`
    })
    .attr('fill', 'none')
    .attr('stroke', '#c0c4cc')
    .attr('stroke-width', 2)

  // ── 节点颜色 ───────────────────────────────
  const colorMap = { product: '#6c5ce7', semi: '#f39c12' }

  const nodeGroup = g
    .append('g')
    .selectAll('g')
    .data(root.descendants().filter((d) => d.data.id !== '__root__'))
    .join('g')
    .attr('transform', (d) => `translate(${d.y}, ${d.x})`)
    .style('cursor', 'pointer')
    .on('click', (e, d) => toggleNode(d))

  // 节点矩形
  nodeGroup
    .append('rect')
    .attr('x', 0)
    .attr('y', -NODE_H / 2)
    .attr('width', NODE_W)
    .attr('height', NODE_H)
    .attr('rx', 8)
    .attr('fill', (d) => colorMap[d.data.nodeType] || '#00b894')
    .attr('stroke', (d) => d3.color(colorMap[d.data.nodeType] || '#00b894').darker(0.3))
    .attr('stroke-width', 2)

  // 折叠指示器
  nodeGroup.each(function (d) {
    const has = !!d.children?.length
    const had = !!d._children?.length
    if (has || had) {
      d3.select(this)
        .append('circle')
        .attr('cx', NODE_W)
        .attr('cy', 0)
        .attr('r', 10)
        .attr('fill', '#fff')
        .attr('stroke', '#999')
      d3.select(this)
        .append('text')
        .attr('x', NODE_W)
        .attr('y', 0)
        .attr('dy', '0.3em')
        .attr('text-anchor', 'middle')
        .text(has ? '−' : '+')
    }
  })

  // 文字
  nodeGroup
    .append('text')
    .attr('x', 12)
    .attr('y', -14)
    .attr('fill', '#fff')
    .attr('font-size', 13)
    .text((d) => d.data.name)
  nodeGroup
    .append('text')
    .attr('x', 12)
    .attr('y', 4)
    .attr('fill', 'rgba(255,255,255,.85)')
    .attr('font-size', 11)
    .text((d) => d.data.code)

  // 描述行
  nodeGroup.each(function (d) {
    const t =
      d.data.nodeType === 'product'
        ? `${d.data.totalMaterials || 0}物料 · ${d.data.totalProcesses || 0}工艺`
        : `×${d.data.quantity}${d.data.quantityUnit || ''}`
    if (t) {
      d3.select(this)
        .append('text')
        .attr('x', 12)
        .attr('y', 20)
        .attr('fill', 'rgba(255,255,255,.7)')
        .attr('font-size', 10)
        .text(t)
    }
  })

  // ✅ 关键：每次画完自动居左对齐，绝不越界
  nextTick(() => fitTreeView())
}

// ✅ 终极稳定：永远居左、永远适应窗口、永远不跑出去
function fitTreeView() {
  if (!d3Zoom || !treeSvgRef.value || !treeContainerRef.value) return

  const svg = treeSvgRef.value
  const wrap = treeContainerRef.value

  const { width: cw, height: ch } = wrap.getBoundingClientRect()

  // 使用 viewBox 获取实际尺寸（比 getBoundingClientRect 更稳定）
  const vb = svg.getAttribute('viewBox')
  if (!vb) return
  const [, , sw, sh] = vb.split(' ').map(Number)
  if (!cw || !ch || !sw || !sh) return

  // 计算最合适的缩放（默认缩小一半，让整体更紧凑）
  const scale = Math.min(cw / sw, ch / sh, 1) * 0.5

  // ★ 左对齐：x 固定为左侧小 padding，不再居中
  const padding = 10
  const x = padding
  const y = (ch - sh * scale) / 2 // y 方向仍然居中

  d3.select(svg)
    .transition()
    .duration(400)
    .call(d3Zoom.transform, d3.zoomIdentity.translate(x, y).scale(scale))
}

function toggleNode(d) {
  const id = d.data.id
  const expSet = new Set(expandedSet.value)
  if (d.children) {
    d._children = d.children
    d.children = null
    expSet.delete(id)
  } else if (d._children) {
    d.children = d._children
    d._children = null
    expSet.add(id)
  }
  expandedSet.value = expSet
  renderTree()
}

function expandAllNodes() {
  const data = filteredTreeData.value
  if (!data || data.length === 0) return
  const root = d3.hierarchy({ id: '__root__', children: data }, (d) => d.children || [])
  const expSet = new Set()
  root.each((d) => {
    if (d.data.id !== '__root__') {
      expSet.add(d.data.id)
      if (d._children) {
        d.children = d._children
        d._children = null
      }
    }
  })
  expandedSet.value = expSet
  renderTree()
}

function collapseAllNodes() {
  // 设为空集合 + firstRenderDone=true → 不会触发首次渲染的自动展开
  // 所有子节点折叠，只显示第一级（产品节点）
  firstRenderDone.value = true
  expandedSet.value = new Set()
  renderTree()
}

watch(filteredTreeData, () => nextTick(() => renderTree()), { deep: true })

let resizeObserver
onMounted(() => {
  const container = treeContainerRef.value
  if (container) {
    resizeObserver = new ResizeObserver(() => renderTree())
    resizeObserver.observe(container)
  }
})

onUnmounted(() => resizeObserver?.disconnect())

// ──── 统计 ────

const topProductCount = computed(() => topProductCodes.value.length)
const semiProductCount = computed(() => {
  const set = new Set()
  Object.values(productBomMap.value).forEach((p) =>
    p.materials.forEach((m) => {
      if (Object.keys(productBomMap.value).includes(m.materialCode)) set.add(m.materialCode)
    }),
  )
  return set.size
})
const materialCount = computed(() => {
  const set = new Set()
  Object.values(productBomMap.value).forEach((p) =>
    p.materials.forEach((m) => set.add(m.materialCode)),
  )
  return set.size
})

const statCards = computed(() => [
  {
    key: 'product',
    label: '成品',
    value: topProductCount.value,
    unit: '种',
    icon: Box,
    gradient: 'linear-gradient(135deg, #6c5ce7, #a29bfe)',
    color: '#6c5ce7',
  },
  {
    key: 'semi',
    label: '半成品',
    value: semiProductCount.value,
    unit: '种',
    icon: SetUp,
    gradient: 'linear-gradient(135deg, #f39c12, #fdcb6e)',
    color: '#e67e22',
  },
  {
    key: 'material',
    label: '物料总数',
    value: materialCount.value,
    unit: '种',
    icon: Goods,
    gradient: 'linear-gradient(135deg, #00b894, #55efc4)',
    color: '#00b894',
  },
  {
    key: 'process',
    label: '制作工艺',
    value: processOptions.value.length,
    unit: '种',
    icon: Cpu,
    gradient: 'linear-gradient(135deg, #0984e3, #74b9ff)',
    color: '#0984e3',
  },
])

// ──── 数据加载 ────

async function loadData() {
  loading.value = true
  try {
    const data = await getBomList()
    rawData.value = data || []
    lastUpdate.value = new Date().toLocaleTimeString('zh-CN', { hour12: false })
    ElMessage.success('BOM数据已同步')
  } catch (e) {
    ElMessage.error('数据加载失败，请检查网络')
    console.error(e)
  } finally {
    loading.value = false
  }
}

const itemOptions = ref([])
const equipmentOptions = ref([])

async function loadItems() {
  try {
    const data = await getItemList()
    itemOptions.value = data || []
  } catch (e) {
    console.error('加载物料列表失败', e)
  }
}

async function loadEquipment() {
  try {
    const data = await getEquipmentList()
    equipmentOptions.value = data || []
  } catch (e) {
    console.error('加载工艺列表失败', e)
  }
}

// ──── 增删改 ────

const dialogVisible = ref(false)
const dialogTitle = ref('新增BOM')
const editingBomId = ref(null)

const getDefaultForm = () => ({
  parentItemId: null,
  childItemId: null,
  peId: null,
  quantity: 0,
  output: 0,
  version: '1.0',
  isActive: 1,
})

const form = ref(getDefaultForm())

function handleAdd() {
  dialogTitle.value = '新增BOM'
  editingBomId.value = null
  form.value = getDefaultForm()
  loadItems()
  loadEquipment()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑BOM'
  editingBomId.value = row.bomId
  form.value = {
    parentItemId: row.parentItemId || null,
    childItemId: row.childItemId || null,
    peId: row.peId || null,
    quantity: row.quantity || 0,
    output: row.output || 0,
    version: row.version || '',
    isActive: row.active ?? row.is_active ?? 1,
  }
  loadItems()
  loadEquipment()
  dialogVisible.value = true
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确认删除该BOM记录？', '删除确认', { type: 'warning' })
    await deleteBom(row.bomId)
    ElMessage.success('删除成功')
    loadData()
  } catch {
    /* ignore */
  }
}

async function submitBomForm() {
  const payload = {
    parentItemId: form.value.parentItemId,
    childItemId: form.value.childItemId,
    peId: form.value.peId || null,
    quantity: form.value.quantity,
    output: form.value.output,
    version: form.value.version,
    isActive: form.value.isActive,
  }
  try {
    if (editingBomId.value) {
      payload.bomId = editingBomId.value
      await updateBom(payload)
      ElMessage.success('更新成功')
    } else {
      await addBom(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('操作失败')
    console.error(e)
  }
}

onMounted(() => {
  loadData()
  loadItems()
  loadEquipment()

  const container = treeContainerRef.value
  if (container) {
    resizeObserver = new ResizeObserver(() => {
      renderTree()
    })
    resizeObserver.observe(container)
  }

  window.addEventListener('resize', () => {
    nextTick(() => renderTree())
  })
})
</script>

<style scoped>
.bom-dashboard {
  min-height: 100vh;
  background: #f5f7fb;
  padding: 24px 32px;
  font-family: 'Inter', 'Helvetica Neue', 'PingFang SC', sans-serif;
  width: 100%;
  box-sizing: border-box;
}
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(12px);
  border-radius: 16px;
  padding: 14px 20px;
  margin-bottom: 20px;
  border: 1px solid rgba(255, 255, 255, 0.6);
  flex-wrap: wrap;
  gap: 12px;
}
.tool-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  width: 100%;
}
.search-input {
  width: 260px;
}
.filter-select {
  width: 140px;
}
.refresh-btn {
  transition: all 0.3s;
}
.refresh-btn:hover {
  transform: rotate(15deg);
}
.record-count {
  display: flex;
  align-items: center;
  gap: 5px;
  background: #f0f2f5;
  padding: 5px 14px;
  border-radius: 20px;
  font-size: 13px;
  color: #606266;
}
.table-container {
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  border-radius: 20px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.6);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.03);
  min-height: 500px;
}
.d3-tree-container {
  width: 100%;
  min-height: 320px;
  max-height: 480px;
  overflow: hidden;
  position: relative;
}
.d3-tree-svg {
  display: block;
  width: 100%;
  height: 100%;
  min-height: 320px;
}
.usage-value {
  font-weight: 600;
  color: #2d3436;
}
.usage-unit {
  font-size: 12px;
  color: #909399;
  margin-left: 3px;
}
.output-value {
  font-weight: 600;
  color: #0984e3;
}
.process-text {
  color: #2d3436;
  display: flex;
  align-items: center;
}
.text-muted {
  color: #c0c4cc;
}
.version-text {
  color: #606266;
  font-size: 13px;
}
.app-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 18px;
  padding: 0 4px;
  font-size: 13px;
  color: #909399;
}
@media (max-width: 1200px) {
  .bom-dashboard {
    padding: 16px;
  }
}
@media (max-width: 768px) {
  .bom-dashboard {
    padding: 16px;
  }
  .toolbar {
    flex-direction: column;
    align-items: stretch;
  }
}
</style>
