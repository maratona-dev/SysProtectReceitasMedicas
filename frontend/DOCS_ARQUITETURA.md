# SysProtect Receitas Médicas — Documentação de Arquitetura do Frontend

## Visão geral

Aplicação Angular 22 standalone, baseada em features, preparada para integração com a API REST do backend SysProtectReceitasMedicas.

Stack: Angular 22, TypeScript, RxJS 7, HttpClient, Reactive Forms, SCSS, Vitest.

## Princípios

- **Feature-based**: cada domínio (receitas, fraudes, dashboard, login…) possui seus próprios componentes, models, services e rotas.
- **Core**: autenticação, guards, interceptores, models comuns e config. Sem lógica de negócio de domínio.
- **Shared**: componentes de UI reutilizáveis (botão, input, tabela, modal, alert, toast…) e utilitários.
- **Separation of concerns**: componentes não fazem chamadas HTTP diretas; consomem services.
- **Sem `any` indiscriminado**: models tipados a partir dos DTOs reais do backend.
- **Token em memória**: access token nunca em localStorage/sessionStorage.

## Estrutura de diretórios

```
src/
├── app/
│   ├── core/                 # Transversal
│   │   ├── auth/             # AuthService + models de auth
│   │   ├── guards/           # authGuard, noAuthGuard, adminGuard
│   │   ├── interceptors/     # authInterceptor, errorInterceptor
│   │   ├── models/           # ApiError, Page, QueryParams, User, Auth
│   │   └── services/
│   │
│   ├── shared/               # Compartilhado entre features
│   │   ├── components/       # button, input, select, textarea, card, badge,
│   │   │                    # alert, modal, confirm-dialog, data-table, pagination,
│   │   │                    # page-header, breadcrumb, search-field, loading-spinner,
│   │   │                    # skeleton, empty-state, error-state, toast, feature-placeholder
│   │   ├── services/         # ToastService
│   │   └── ...
│   │
│   ├── layout/               # Layout da área autenticada
│   │   ├── main-layout/      # shell (sidebar + header + router-outlet)
│   │   ├── sidebar/          # navegação respeitando roles
│   │   ├── header/           # perfil do usuário + logout
│   │   └── footer/
│   │
│   ├── features/             # Domínios de negócio
│   │   ├── login/            # página pública de login
│   │   ├── dashboard/        # painel com dados reais da API
│   │   ├── receitas/         # listagem, cadastro, detalhe (integrado à API)
│   │   ├── fraudes/          # listagem e detalhe (integrado à API)
│   │   ├── pacientes/        # estrutura aguardando endpoint backend
│   │   ├── medicos/          # estrutura aguardando endpoint backend
│   │   ├── medicamentos/     # estrutura aguardando endpoint backend
│   │   ├── analises/         # estrutura (parcial)
│   │   ├── usuarios/         # estrutura (admin, sem endpoint)
│   │   ├── regras/           # estrutura (admin, sem endpoint)
│   │   ├── auditoria/        # estrutura (sem endpoint)
│   │   ├── not-found/        # 404
│   │   └── access-denied/    # 403
│   │
│   ├── app.config.ts         # providers globais (HttpClient + interceptores + router)
│   ├── app.routes.ts         # roteamento com lazy loading e guards
│   ├── app.ts / app.html     # raiz (router-outlet)
│   └── app.spec.ts
│
├── environments/
│   ├── environment.ts        # desenvolvimento
│   └── environment.prod.ts   # produção
│
├── styles/
│   ├── _variables.scss       # paleta, espaçamento, breakpoints, tipografia
│   ├── _reset.scss
│   ├── _typography.scss
│   ├── _mixins.scss
│   ├── _components.scss      # componentes de base do design system
│   └── styles.scss           # ponto de entrada
│
└── assets/
```

## Convenções

- Componentes standalone (sem NgModules).
- Guards e interceptores como funções funcionais (`HttpInterceptorFn`, `CanActivateFn`).
- Sinais (`signal`, `computed`) para estado reativo.
- Nomes de arquivo em kebab-case; classes/components em PascalCase.
- Seletores com prefixo `app-`.
- Models em `*.models.ts` dentro de cada feature (domínio) ou `core/models` (comum).
- Services com `providedIn: 'root'`.
- URLs centralizadas via `environment.apiUrl + environment.apiPrefix`; nenhum service monta URL espalhada.

## Roteamento e lazy loading

Todas as rotas da área autenticada envolvem `MainLayoutComponent` (sidebar + header). Carregamento sob demanda via `loadComponent` / `loadChildren`.

- `/login` — público, sem layout autenticado, `noAuthGuard`.
- `/dashboard`, `/receitas`, `/fraudes` etc. — autenticado, `authGuard`.
- `/usuarios`, `/regras`, `/auditoria` — `adminGuard` (role ADMIN).
- `/403`, `/404` — páginas de erro.
- `**` → `/404`.

## Autenticação

- `AuthService` expõe `status`, `user`, `error`, `isAuthenticated`, `hasRole`, `login`, `logout`, `getAccessToken`.
- Token armazenado **apenas em memória**.
- `authInterceptor` injeta `Authorization: Bearer <token>`.
- `errorInterceptor` trata 401 (logout), 403 (página 403), 404 (página 404) e propaga erros para o caller.
- Não há armazenamento em localStorage/sessionStorage.

## Testes

- Vitest + Angular testing utilities (`TestBed`, `HttpClientTestingModule`).
- Testes de service (HTTP com `HttpTestingController`), guard e componente raiz.
- Executar: `npm test` (ou `npx ng test --watch=false`).

## Execução local

```bash
cd frontend
npm install
npm start          # ng serve — http://localhost:4200
npm run build      # build de produção em dist/
npm test           # suíte de testes
```

O backend expõe a API em `http://localhost:8080/api/v1` e permite CORS de `http://localhost:4200` (com credenciais).

## Limitações conhecidas (conforme backend)

O backend **não implementa** os controllers HTTP para: pacientes, médicos, medicamentos, usuários, tipo de fraude, unidades gestoras e auditoria. Estas funcionalidades possuem estrutura de frontend (rota + componente + service aguardando), mas **não estão integradas a endpoint real** — nenhum dado fictício é apresentado como real.

O endpoint de autenticação `POST /api/v1/auth/login` **está implementado** no backend (`AuthController`).

Os únicos endpoints integrados atualmente: receitas, fraudes, autenticação (login), cenários de teste, condições de teste, talões ativos, talões suspensos e processamento IA.
