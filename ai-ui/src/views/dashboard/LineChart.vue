<template>
  <div :class="className" :style="{height:height,width:width}" />
</template>

<script>
import * as echarts from 'echarts'
require('echarts/theme/macarons') // echarts theme
import resize from './mixins/resize'

export default {
  mixins: [resize],
  props: {
    className: {
      type: String,
      default: 'chart'
    },
    width: {
      type: String,
      default: '100%'
    },
    height: {
      type: String,
      default: '350px'
    },
    autoResize: {
      type: Boolean,
      default: true
    },
    // 新版：{ labels: string[], data: number[] | (number|null)[], name?: string, highlightIndex?: number }
    // 兼容旧版：{ expectedData: number[], actualData: number[] }
    chartData: {
      type: Object,
      required: true
    }
  },
  data() {
    return {
      chart: null
    }
  },
  watch: {
    chartData: {
      deep: true,
      handler(val) {
        this.setOptions(val)
      }
    }
  },
  mounted() {
    this.$nextTick(() => {
      this.initChart()
    })
  },
  beforeDestroy() {
    if (!this.chart) {
      return
    }
    this.chart.dispose()
    this.chart = null
  },
  methods: {
    initChart() {
      this.chart = echarts.init(this.$el, 'macarons')
      this.setOptions(this.chartData)
    },
    setOptions(data = {}) {
      // 兼容处理
      let labels = data.labels
      let seriesName = data.name || 'value'
      let seriesData = data.data
      const highlightIndex = typeof data.highlightIndex === 'number' ? data.highlightIndex : null

      // 如果是旧版数据结构，则映射为新版：使用 expectedData 作为单线，默认一周英文标签
      if (!labels && (data.expectedData || data.actualData)) {
        labels = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun']
        seriesData = Array.isArray(data.expectedData) ? data.expectedData : data.actualData
        seriesName = Array.isArray(data.expectedData) ? 'expected' : 'actual'
      }

      const option = {
        xAxis: {
          type: 'category',
          data: labels || [],
          boundaryGap: false,
          axisTick: { show: false }
        },
        grid: {
          left: 10,
          right: 10,
          bottom: 20,
          top: 30,
          containLabel: true
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'cross' },
          padding: [5, 10]
        },
        yAxis: {
          type: 'value',
          axisTick: { show: false }
        },
        series: [
          {
            name: seriesName,
            smooth: false,
            type: 'line',
            connectNulls: false,
            showSymbol: true,
            symbolSize: 6,
            itemStyle: {
              color: '#3888fa'
            },
            lineStyle: {
              color: '#3888fa',
              width: 2
            },
            areaStyle: null,
            data: seriesData || []
          }
        ]
      }

      if (highlightIndex != null && labels && labels[highlightIndex] != null && Array.isArray(seriesData)) {
        const value = seriesData[highlightIndex]
        option.series[0].markPoint = {
          symbol: 'circle',
          symbolSize: 8,
          itemStyle: { color: '#3888fa' },
          label: { show: false },
          data: [
            { coord: [labels[highlightIndex], value] }
          ]
        }
      }

      this.chart.setOption(option)
    }
  }
}
</script>
