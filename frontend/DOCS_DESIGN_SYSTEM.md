# SysProtect Receitas Médicas — Design System

## Objetivo

Transmitir confiabilidade, clareza, segurança, organização, profissionalismo e precisão
para um sistema de gestão e análise de receitas médicas.

## Paleta de cores

### Cores institucionais
| Variável | Valor | Uso |
|----------|-------|-----|
| `--color-primary` | `#0B1F33` | Azul escuro institucional — títulos, marca, elementos principais |
| `--color-primary-light` | `#123B66` | Azul médio — destaques |
| `--color-secondary` | `#4A6FA5` | Azul secundário |
| `--color-secondary-hover` | `#3A5A8A` | Hover secundário |

### Neutros
| Variável | Valor | Uso |
|----------|-------|-----|
| `--color-white` | `#ffffff` | Fundo de cards, superfície |
| `--color-gray-50` | `#F8F9FB` | Fundo geral da aplicação |
| `--color-gray-100` | `#F1F3F5` | Borda sutil, fundo de subtítulo |
| `--color-gray-200` | `#E4E7EB` | Borda de tabelas, divisor |
| `--color-gray-300` | `#C9D0D9` | Borda de input inativo |
| `--color-gray-400` | `#8A94A3` | Placeholder, texto auxiliar fraco |
| `--color-gray-500` | `#6B7280` | Texto secundário, legendas |
| `--color-gray-600` | `#4B5563` | Texto de corpo |
| `--color-gray-700` | `#374151` | Labels, texto forte |
| `--color-gray-800` | `#1F2937` | Títulos, texto principal |
| `--color-gray-900` | `#111827` | Texto máximo contraste |

### Cores de estado (significado consistente)
| Variável | Valor | Significado |
|----------|-------|-------------|
| `--color-success` | `#1E7A46` | Sucesso, resolvido, normal |
| `--color-success-light` | `#E9F7EF` | Fundo de alerta de sucesso |
| `--color-warning` | `#B45309` | Atenção, suspeita, não resolvido |
| `--color-warning-light` | `#FDF3E3` | Fundo de alerta de atenção |
| `--color-error` | `#B91C1C` | Erro, fraude confirmada, falha |
| `--color-error-light` | `#FEF2F2` | Fundo de alerta de erro |
| `--color-info` | `#0B1F33` | Informação |
| `--color-info-light` | `#E8EEF5` | Fundo de aviso informativo |

## Tipografia

Família: `Inter` (fallback: system-ui, sans-serif).

| Escala | Valor | Uso |
|--------|-------|-----|
| `--font-size-xs` | `0.75rem` | Legendas, texto auxiliar |
| `--font-size-sm` | `0.875rem` | Inputs, tabelas, rótulos |
| `--font-size-base` | `1rem` | Texto principal |
| `--font-size-lg` | `1.125rem` | Títulos de seção, cards |
| `--font-size-xl` | `1.25rem` | Títulos h3 |
| `--font-size-2xl` | `1.5rem` | Títulos h2, páginas |
| `--font-size-3xl` | `1.875rem` | Títulos h1 |
| `--font-size-4xl` | `2.25rem` | Destaques grandes |

Pesos: 400 (normal), 500 (médio), 600 (semibold), 700 (negrito).
Altura de linha: 1.25 (tight), 1.5 (normal), 1.75 (relaxed).

Valores numéricos usam fonte mono com `tabular-nums` para alinhamento em colunas.

## Espaçamento

Escala de 0.25rem a 3rem (`--space-1` … `--space-12`). Cards com padding generoso,
gutters consistentes entre seções.

## Layout

- Sidebar: 260px (colapsável para 72px em telas pequenas).
- Header: 64px fixo, sticky no topo.
- Container máximo: 1200px.
- Breakpoints: sm 640px, md 768px, lg 1024px, xl 1280px.

## Componentes compartilhados

Todos acessíveis, responsivos e com foco visível.

| Componente | Seletor | Descrição |
|------------|---------|-----------|
| Button | `app-button` | primary, secondary, outline, ghost, danger; tamanhos sm/base/lg |
| Input | `app-input` | texto, email, senha, número, data, datetime-local; suporte a `formControl` e `ngModel` |
| Select | `app-select` | seleção com opções |
| Textarea | `app-textarea` | texto multilinhas |
| Card | `app-card` | superfície com borda e sombra sutil |
| Badge | `app-badge` | default, success, warning, error, info |
| Alert | `app-alert` | error, success, warning, info; fechável |
| Modal | `app-modal` | sobreposição com título, corpo e rodapé |
| ConfirmDialog | `app-confirm-dialog` | confirmação de ação destrutiva |
| DataTable | `app-data-table` | tabela com ordenação e ações de linha |
| Pagination | `app-pagination` | paginação numérica com resumo |
| PageHeader | `app-page-header` | título, subtítulo e ações da página |
| Breadcrumb | `app-breadcrumb` | navegação hierárquica |
| SearchField | `app-search-field` | campo de busca com limpar |
| LoadingSpinner | `app-loading-spinner` | indicador de carregamento |
| Skeleton | `app-skeleton` | placeholder animado |
| EmptyState | `app-empty-state` | estado vazio com ação opcional |
| ErrorState | `app-error-state` | estado de erro com tentativa novamente |
| Toast (serviço + componente) | `app-toast` | notificações temporárias (sucesso, erro, aviso, info) |
| FeaturePlaceholder | `app-feature-placeholder` | funcionalidade aguardando endpoint backend |

## Regras visuais

- Sem gradientes excessivos. Sem sombras exageradas (apenas `shadow-sm` e `shadow-md`).
- Sem elementos decorativos desnecessários.
- Botões consistentes; ícones não exibidos como texto puro (emojis usados com moderação em badges/estados).
- Formulários não cortados; labels visíveis e mensagens de erro acessíveis.
- Layout responsivo: sidebar colapsa em mobile; tabelas com scroll horizontal; cards empilhados abaixo de 768px.

## Estados de carregamento e erro

- Skeleton durante requisições.
- EmptyState quando não há dados.
- ErrorState com ação "Tentar novamente" em falhas.
- Alert inline para mensagens de validação.

## Arquivos

- `src/styles/_variables.scss` — cores, espaçamento, breakpoints, tipografia.
- `src/styles/_reset.scss` — reset e base.
- `src/styles/_typography.scss` — tipografia.
- `src/styles/_mixins.scss` — mixins de foco, botão, input, badge.
- `src/styles/_components.scss` — estilos base dos componentes de UI.
- `src/styles/styles.scss` — ponto de entrada e reexportação.
