<!--
=========================================================
Projeto.......: ProofChain
Módulo........: Core / Components / Base
Arquivo.......: BaseIcon.vue
Versão........: 1.1.0

Descrição:
Componente base para renderização padronizada de ícones vetoriais
sólidos (fill="currentColor") do Design System ProofChain.

Responsabilidades:
- Centralizar os ícones de ação das tabelas administrativas
  (visualizar, atualizar, desabilitar, reativar e excluir).
- Garantir contraste e nitidez em qualquer densidade de pixels (DPI).
- Permitir controle de tamanho e variantes cromáticas via tokens.
=========================================================
-->

<template>
  <svg
    class="base-icon"
    :class="[
      `base-icon--${size}`,
      variant ? `base-icon--${variant}` : null,
    ]"
    viewBox="0 0 24 24"
    :aria-label="ariaLabel || undefined"
    :aria-hidden="ariaLabel ? undefined : 'true'"
    role="img"
  >
    <template v-for="(path, index) in iconPaths" :key="index">
      <path
        :d="path.d"
        fill="currentColor"
        :fill-rule="path.fillRule"
        :clip-rule="path.clipRule"
      />
    </template>
  </svg>
</template>

<script setup lang="ts">
import { computed } from 'vue'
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
export type BaseIconVariant = 'primary' | 'secondary' | 'warning' | 'danger' | 'success' | 'inverse'

interface IconPathDefinition {
  d: string
  fillRule?: 'nonzero' | 'evenodd'
  clipRule?: 'nonzero' | 'evenodd'
}

const ICON_PATHS: Record<BaseIconName, IconPathDefinition[]> = {
  view: [
    {
      d: 'M12 4.5C6.5 4.5 2.1 8.1 1 12c1.1 3.9 5.5 7.5 11 7.5s9.9-3.6 11-7.5c-1.1-3.9-5.5-7.5-11-7.5Zm0 11.5a4 4 0 1 1 0-8 4 4 0 0 1 0 8Zm0-6a2 2 0 1 0 0 4 2 2 0 0 0 0-4Z',
      fillRule: 'evenodd',
      clipRule: 'evenodd',
    },
  ],
  eye: [
    {
      d: 'M12 4.5C6.5 4.5 2.1 8.1 1 12c1.1 3.9 5.5 7.5 11 7.5s9.9-3.6 11-7.5c-1.1-3.9-5.5-7.5-11-7.5Zm0 11.5a4 4 0 1 1 0-8 4 4 0 0 1 0 8Zm0-6a2 2 0 1 0 0 4 2 2 0 0 0 0-4Z',
      fillRule: 'evenodd',
      clipRule: 'evenodd',
    },
  ],
  edit: [
    {
      d: 'M16.86 2.94a2.5 2.5 0 0 1 3.54 3.54l-1.36 1.36-3.54-3.54 1.36-1.36ZM14.08 5.72 3.5 16.3V20.5h4.2L18.28 9.92l-4.2-4.2Z',
    },
  ],
  pencil: [
    {
      d: 'M16.86 2.94a2.5 2.5 0 0 1 3.54 3.54l-1.36 1.36-3.54-3.54 1.36-1.36ZM14.08 5.72 3.5 16.3V20.5h4.2L18.28 9.92l-4.2-4.2Z',
    },
  ],
  disable: [
    {
      d: 'M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20ZM6.34 7.76a7.5 7.5 0 0 0 9.9 9.9L6.34 7.76Zm11.32 8.48a7.5 7.5 0 0 0-9.9-9.9l9.9 9.9Z',
      fillRule: 'evenodd',
      clipRule: 'evenodd',
    },
  ],
  ban: [
    {
      d: 'M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20ZM6.34 7.76a7.5 7.5 0 0 0 9.9 9.9L6.34 7.76Zm11.32 8.48a7.5 7.5 0 0 0-9.9-9.9l9.9 9.9Z',
      fillRule: 'evenodd',
      clipRule: 'evenodd',
    },
  ],
  enable: [
    {
      d: 'M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20Zm4.7 8.2-5.3 5.3a1 1 0 0 1-1.4 0l-2.7-2.7a1 1 0 1 1 1.4-1.4l2 2 4.6-4.6a1 1 0 1 1 1.4 1.4Z',
      fillRule: 'evenodd',
      clipRule: 'evenodd',
    },
  ],
  check: [
    {
      d: 'M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20Zm4.7 8.2-5.3 5.3a1 1 0 0 1-1.4 0l-2.7-2.7a1 1 0 1 1 1.4-1.4l2 2 4.6-4.6a1 1 0 1 1 1.4 1.4Z',
      fillRule: 'evenodd',
      clipRule: 'evenodd',
    },
  ],
  delete: [
    {
      d: 'M9 2.5A1.5 1.5 0 0 0 7.5 4v1H4a1 1 0 0 0 0 2h1v12a2.5 2.5 0 0 0 2.5 2.5h9A2.5 2.5 0 0 0 19 19V7h1a1 1 0 1 0 0-2h-3.5V4A1.5 1.5 0 0 0 15 2.5H9Zm1.5 2.5h3V4h-3v1Zm-.5 4.5a1 1 0 0 1 1 1v6a1 1 0 1 1-2 0v-6a1 1 0 0 1 1-1Zm4 0a1 1 0 0 1 1 1v6a1 1 0 1 1-2 0v-6a1 1 0 0 1 1-1Z',
      fillRule: 'evenodd',
      clipRule: 'evenodd',
    },
  ],
  trash: [
    {
      d: 'M9 2.5A1.5 1.5 0 0 0 7.5 4v1H4a1 1 0 0 0 0 2h1v12a2.5 2.5 0 0 0 2.5 2.5h9A2.5 2.5 0 0 0 19 19V7h1a1 1 0 1 0 0-2h-3.5V4A1.5 1.5 0 0 0 15 2.5H9Zm1.5 2.5h3V4h-3v1Zm-.5 4.5a1 1 0 0 1 1 1v6a1 1 0 1 1-2 0v-6a1 1 0 0 1 1-1Zm4 0a1 1 0 0 1 1 1v6a1 1 0 1 1-2 0v-6a1 1 0 0 1 1-1Z',
      fillRule: 'evenodd',
      clipRule: 'evenodd',
    },
  ],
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

const iconPaths = computed(() => ICON_PATHS[props.name] ?? [])
</script>
