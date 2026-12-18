# Módulo Dashboard — ProofChain (MVP)

## Estrutura de Arquivos Incluída
```text
src/
└── modules/
    └── dashboard/
        ├── types/
        │   └── Dashboard.types.ts
        ├── services/
        │   └── Dashboard.service.ts
        ├── composables/
        │   └── useDashboard.ts
        └── views/
            └── Dashboard/
                ├── DashboardView.vue
                └── DashboardView.css
```

## Como Instalar no Projeto
1. Extraia a pasta `src/` diretamente na raiz do seu repositório frontend (`proofchain-frontend`), mesclando com a pasta `src/modules/` existente.
2. Registre a rota no arquivo `src/router/index.ts` (dentro das rotas autenticadas do layout principal):

```ts
{
  path: '/dashboard',
  name: 'Dashboard',
  component: () => import('@/modules/dashboard/views/Dashboard/DashboardView.vue'),
  meta: { requiresAuth: true }
}
```
