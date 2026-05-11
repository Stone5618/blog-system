<template>
  <span
    class="inline-flex items-center rounded-full transition-colors"
    :class="sizeClasses"
    :style="tagStyle"
  >
    {{ tag.name }}
  </span>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { Tag } from '@/types'

const props = withDefaults(
  defineProps<{
    tag: Tag
    size?: 'small' | 'default' | 'large'
  }>(),
  {
    size: 'default',
  }
)

const sizeClasses = computed(() => {
  const sizes = {
    small: 'px-2 py-0.5 text-xs',
    default: 'px-3 py-1 text-sm',
    large: 'px-4 py-1.5 text-base',
  }
  return sizes[props.size]
})

const tagStyle = computed(() => {
  const color = props.tag.color || '#3b82f6'
  const textColor = isLightColor(color) ? '#374151' : '#ffffff'
  return {
    backgroundColor: `${color}20`,
    color: color,
    border: `1px solid ${color}40`,
  }
})

const isLightColor = (hex: string): boolean => {
  const c = hex.substring(1)
  const rgb = parseInt(c, 16)
  const r = (rgb >> 16) & 0xff
  const g = (rgb >> 8) & 0xff
  const b = (rgb >> 0) & 0xff
  const luma = 0.2126 * r + 0.7152 * g + 0.0722 * b
  return luma > 128
}
</script>
