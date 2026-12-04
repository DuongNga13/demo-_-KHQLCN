# Hệ thống Quản lý Khoa học và Công nghệ - VJU QLKHCN (Frontend)

Giao diện người dùng của **Hệ thống Quản lý Khoa học và Công nghệ - VJU QLKHCN** (`QLKHCN`) là hệ thống quản lý nghiên cứu/học tập khoa học công nghệ thuộc **Trường Đại học Việt Nam (VJU)**.

Ứng dụng được xây dựng trên **React Router v8 (framework mode) + Nitro/H3 + React 19 + TypeScript**, có **TanStack Query 5** và **Tailwind CSS**. Frontend không dùng dữ liệu giả lập — *zero mock data* — dữ liệu thật được nối với backend.

## 1. Tổng quan

- **Tên hệ thống:** Hệ thống Quản lý Khoa học và Công nghệ - VJU QLKHCN.
- **Mục đích:** Cung cấp giao diện cho quản lý khoa học công nghệ, nghiên cứu sinh viên, hướng dẫn luận văn và hội thảo khoa học.
- **Tech stack chính:** React Router v8 + Nitro/H3, React 19, TypeScript, TanStack Query 5, Tailwind CSS, Drizzle ORM cho hạ tầng nội bộ.

## 2. Hướng dẫn chạy local

```bash
pnpm install
pnpm dev          # http://localhost:8080
pnpm typecheck
pnpm test
pnpm build
```

## 3. Cấu trúc tổng thể

```text
figma-design-code-4da/
├── actions/                        # Agent actions dùng chung cho UI + agent
├── app/                            # ⭐ Toàn bộ mã nguồn Frontend
├── docs/                           # Tài liệu kỹ thuật (api, archi, decisions, design)
├── drizzle/                        # Schema + migrations
├── public/                         # Tài nguyên tĩnh
├── scripts/                        # Script hỗ trợ migration
├── server/                         # Backend hạ tầng / API nội bộ
└── tests/                          # Kiểm thử tự động
```

## 4. Cấu trúc chi tiết Frontend trong `app/`

### 4.1. Giao diện (`components/` + `styles/`)

```text
app/components/
├── layout/          # Layout, PortalHeader, PortalSidebar, SceneBackdrop
├── login/           # Login, Recovery, OTP, Reset
├── dashboard/       # Dashboard, OverviewStatsPanel, dashboard-icons, modals
├── academic/        # AcademicModuleView
├── accounts/        # AccountsModuleView
├── shared/          # shared/table, shared/modals
└── ui/              # Primitive component cơ bản

app/styles/
├── base/            # global.css, tokens.css
├── layouts/         # portal-*.css
└── pages/           # dashboard.css, login*.css
```

### 4.2. Cấu hình & nghiệp vụ (`config/` + `forms/`)

```text
app/config/         # navigation.ts
app/forms/          # module-registry, module-schema.types, module-validation, form-field-meta,
                   # module form configs theo nghiệp vụ
```

### 4.3. Dữ liệu & API (`api/` + `hooks/` + `types/` + `lib/`)

```text
app/api/            # HTTP client theo domain + module adapters
app/hooks/          # useSession, useModuleCrud, useNotifications, useOverviewStats, useNavigationState
app/types/          # TypeScript types cho client
app/lib/            # api/client.ts, api/routes.ts, api/query-keys.ts, errors.ts, roles.ts, ...
```

### 4.4. Kết cấu tối thiểu của `app/`

```text
app/
├── api/                    # Client API theo domain + module adapters
├── components/
├── config/
├── design-system.ts
├── entry.client.tsx
├── entry.server.tsx
├── forms/
├── hooks/
├── i18n/
├── lib/
├── providers/
├── routes/
├── styles/
├── types/
└── vite-env.d.ts
```

## 5. Backend / Kiến trúc hạ tầng

- `server/`: security, services, routes API `/api/v1`, storage, db, plugins, bootstrap.
- `actions/`: agent actions.
- `drizzle/`: schema + migration.
- `docs/`: tài liệu kỹ thuật.

## 6. Kiểm thử & build

```bash
pnpm typecheck
pnpm test
pnpm build
```

Các gate chính:

- Mỗi file ≤ 400 dòng trong `app/` và `server/`.
- Zero mock data / localStorage CRUD.
- Zero hardcoded hex / off-palette Tailwind trong UI.
- i18n + form metadata tests.

## 7. Ghi chú

- Routing nằm trong `app/routes/` + `app/routes.ts`.
- Styles được tổ chức thành `base`, `layouts`, `pages`.
- UI chia nhỏ theo domain: `dashboard`, `layout`, `login`, `academic`, `accounts`, `shared`, `ui`.
- API client nằm trong `app/lib/api/client.ts`; auth API nằm trong `app/api/auth.api.ts`.
