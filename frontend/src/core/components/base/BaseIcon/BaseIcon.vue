<template>
  <component
    :is="iconComponent"
    class="base-icon"
    :class="[
      `base-icon--${size}`,
      variant ? `base-icon--${variant}` : null,
    ]"
    :aria-label="ariaLabel || undefined"
    :aria-hidden="ariaLabel ? undefined : 'true'"
    role="img"
    :stroke-width="1.75"
  />
</template>

<script setup lang="ts">
import { computed, type Component } from 'vue'
import { Eye, Pencil, Ban, CheckCircle2, Trash2 } from 'lucide-vue-next'
import './BaseIcon.css'

export type BaseIconName =
  | 'view'
  | 'eye'
  | 'edit'
  | 'pencil'
  | 'disable'
  | 'ban'
  | 'enable'
  | 'check'
  | 'delete'
  | 'trash'

export type BaseIconSize = 'xs' | 'sm' | 'md' | 'lg' | 'xl'
export type BaseIconVariant =
  | 'primary'
  | 'secondary'
  | 'warning'
  | 'danger'
  | 'success'
  | 'inverse'

const ICON_MAP: Record<BaseIconName, Component> = {
  view: Eye,
  eye: Eye,
  edit: Pencil,
  pencil: Pencil,
  disable: Ban,
  ban: Ban,
  enable: CheckCircle2,
  check: CheckCircle2,
  delete: Trash2,
  trash: Trash2,
}

const props = withDefaults(
  defineProps<{
    name: BaseIconName
    size?: BaseIconSize
    variant?: BaseIconVariant
    ariaLabel?: string
  }>(),
  {
    size: 'md',
  },
)

const iconComponent = computed(() => ICON_MAP[props.name])
</script>
