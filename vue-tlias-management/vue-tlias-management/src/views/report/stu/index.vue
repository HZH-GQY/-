<script setup>
import { onMounted, onBeforeUnmount, ref } from 'vue'
import * as echarts from 'echarts'
import { studentDegreeData, studentCountData } from '../../../api/report'

const leftChartRef = ref(null)
const rightChartRef = ref(null)
let leftChart = null
let rightChart = null

// 解析学历或班级数据 -> { names: [], values: [] }
const transformData = (res) => {
  let arr = []
  if (!res) return { names: ['无数据'], values: [0] }

  // 常见包装：{ code,msg,data: { clazzList: [...], dataList: [...] } }
  if (res?.data && typeof res.data === 'object') {
    const d = res.data
    if (Array.isArray(d.clazzList) && Array.isArray(d.dataList)) {
      const n = Math.min(d.clazzList.length, d.dataList.length)
      for (let i = 0; i < n; i++) arr.push({ name: d.clazzList[i], value: d.dataList[i] })
    } else if (Array.isArray(d) && d.length) {
      arr = d
    } else if (!Array.isArray(d) && typeof d === 'object') {
      // fallback: if data is object mapping {name: value, ...}
      arr = Object.keys(d).map(k => ({ name: k, value: d[k] }))
    }
  } else if (Array.isArray(res)) {
    arr = res
  } else if (res && typeof res === 'object') {
    // 如果直接是 { clazzList:..., dataList:... } 的顶层结构
    if (Array.isArray(res.clazzList) && Array.isArray(res.dataList)) {
      const n = Math.min(res.clazzList.length, res.dataList.length)
      for (let i = 0; i < n; i++) arr.push({ name: res.clazzList[i], value: res.dataList[i] })
    } else {
      arr = Object.keys(res).map(k => ({ name: k, value: res[k] }))
    }
  }

  const names = []
  const values = []
  arr.forEach(item => {
    const name = item.name ?? item.degree ?? item.label ?? '未知'
    const val = Number(item.value ?? item.count ?? 0)
    names.push(name)
    values.push(val)
  })
  if (names.length === 0) return { names: ['无数据'], values: [0] }
  return { names, values }
}

// 解析环形图数据 -> [{name,value}, ...]
const transformRingData = (res) => {
  if (!res) return [{ name: '无数据', value: 1 }]
  let arr = []
  if (Array.isArray(res)) arr = res
  else if (res?.data && Array.isArray(res.data)) arr = res.data
  else if (res && typeof res === 'object') {
    // { male:1, female:2 } 或 { data: {...} }
    if (res?.data && typeof res.data === 'object' && !Array.isArray(res.data)) {
      arr = Object.keys(res.data).map(k => ({ name: k, value: Number(res.data[k] ?? 0) }))
    } else if (!res.data) {
      arr = Object.keys(res).map(k => ({ name: k, value: Number(res[k] ?? 0) }))
    }
  }
  if (arr.length === 0) return [{ name: '无数据', value: 1 }]
  return arr.map(item => ({ name: item.name ?? item.label ?? '未知', value: Number(item.value ?? item.count ?? 0) }))
}

const resizeCharts = () => { leftChart?.resize(); rightChart?.resize(); }

const initLeftChart = ({ names, values }) => {
  if (!leftChartRef.value) return
  leftChart = echarts.init(leftChartRef.value)
  const option = {
  title: { text: '班级人数统计', left: 'center' },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '6%', right: '6%', bottom: '8%', top: 60 },
    xAxis: { type: 'category', data: names, axisTick: { alignWithLabel: true }, axisLabel: { interval: 0, rotate: 0 } },
    yAxis: { type: 'value' },
    series: [{ name: '数量', type: 'bar', data: values, barWidth: '40%', itemStyle: { color: '#5470C6' }, label: { show: true, position: 'top' } }]
  }
  leftChart.setOption(option)
}

const initRightChart = (data) => {
  if (!rightChartRef.value) return
  rightChart = echarts.init(rightChartRef.value)
  const option = {
    title: { text: '学员学历统计', left: 'center' },
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      name: '人数',
      type: 'pie',
      radius: ['45%', '70%'],
      avoidLabelOverlap: false,
      label: { show: true, position: 'outside', formatter: '{b}: {c}' },
      emphasis: { label: { show: true, fontSize: '14', fontWeight: 'bold' } },
      labelLine: { show: true },
      data
    }]
  }
  rightChart.setOption(option)
}

onMounted(async () => {
  try {
    const [degRes, cntRes] = await Promise.all([studentDegreeData(), studentCountData()])
    // 左图显示班级人数（使用 studentCountData），右图显示学历分布（使用 studentDegreeData）
    const left = transformData(cntRes)
    const right = transformRingData(degRes)
    initLeftChart(left)
    initRightChart(right)
    window.addEventListener('resize', resizeCharts)
  } catch (e) {
    console.error('加载统计数据失败', e)
    initLeftChart(transformData(null))
    initRightChart(transformRingData(null))
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  if (leftChart) { leftChart.dispose(); leftChart = null }
  if (rightChart) { rightChart.dispose(); rightChart = null }
})
</script>

<template>
  <div class="report-page">
    <div class="dashboard">
      <div class="left-col">
        <div class="panel">
          <div class="panel-body">
            <div ref="leftChartRef" class="chart chart-left"></div>
          </div>
        </div>
      </div>
      <div class="vertical-split"></div>
      <div class="right-col">
        <div class="panel">
          <div class="panel-body">
            <div ref="rightChartRef" class="chart chart-right"></div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.report-page { padding: 18px 24px }
.dashboard { display: flex; gap: 24px; align-items: flex-start }
.left-col { flex: 1.6 }
.right-col { flex: 1 }
.vertical-split { width: 1px; background: #e9e9e9 }
.panel { background: #fff; border-radius: 6px; box-shadow: 0 1px 6px rgba(0,0,0,0.06); padding: 12px }
.panel-body { padding: 8px 6px }
.chart { width: 100% }
.chart-left { height: 520px } /* left chart taller */
.chart-right { height: 480px } /* right donut slightly smaller */

/* responsive tweak */
@media (max-width: 900px) {
  .dashboard { flex-direction: column }
  .vertical-split { display: none }
  .left-col, .right-col { flex: none; width: 100% }
  .chart-left, .chart-right { height: 360px }
}
</style>
