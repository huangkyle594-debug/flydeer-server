# 12-用户服务-api

> 面向前端 / 前端 AI 联调的接口说明。覆盖 `AuthController`、`UserController`、`AdminController`、`DelegationController`。  
> 错误码与 HTTP 映射见 [14-错误码.md](./14-错误码.md)。HTTP 状态与统一响应结构见本文「约定」一节。

**Base URL（本地默认）**：`http://localhost:8080`

---

## 1. 约定

### 1.1 统一响应信封

除 OAuth Callback（302 跳转）外，均返回：

```json
{
  "code": 0,
  "message": "ok",
  "data": {}
}
```

| 字段 | 类型 | 说明 |
|---|---|---|
| `code` | int | `0` 表示成功；非 0 为业务错误码，见 [14-错误码](./14-错误码.md) |
| `message` | string | 提示文案 |
| `data` | object / array / null | 成功时的载荷；无数据时可为 `null` |

### 1.2 认证方式

| 凭证 | 传递方式 | 用途 |
|---|---|---|
| Access Token | 请求头 `Authorization: Bearer <accessToken>` | 访问需登录接口 |
| Refresh Token | Cookie（默认名 `refresh_token`，Path=`/api/v1/auth`，HttpOnly，SameSite=Lax） | 仅刷新 / 登出相关；登录与 OAuth 回调由服务端 `Set-Cookie` |

Controller 通过参数注解 `@AuthCheck` 解析身份：

| 接口类型 | 典型要求 |
|---|---|
| 认证类（发码、登录、OAuth、刷新） | 匿名可访问（可不带 Token） |
| 用户 / 委托类 | 必须已登录（`AUTHENTICATED`）；改资料、发起 / 接受 / 撤销委托要求已实名（`VERIFIED`） |
| 管理员类（禁用账户等） | 必须已登录且 userId ∈ `app.user.admin-ids`（`ADMIN`） |

未登录访问受保护接口时，通常返回 **HTTP 401**。需要「已校验」而 Token 未 verified 时为 **HTTP 403**。

资料长度上限来自配置：`app.user.max-name-length`（默认 10）、`app.user.max-avatar-url-length`（默认 512）、`app.user.max-bio-length`（默认 200）。

### 1.3 通用枚举

**LoginChannelEnum**

| 值 | 说明 |
|---|---|
| `PHONE` | 手机号 |
| `GITEE` | Gitee |
| `GITHUB` | GitHub |

**DelegateRelationEnum**

| 值 | 含义 |
|---|---|
| `DELEGATOR` | 我代理的（我是代理人） |
| `DELEGATED` | 代理我的（我是被代理人） |

**DelegateStatusEnum**

| 值 | 含义 |
|---|---|
| `PENDING` | 待接受 |
| `ACCEPTED` | 已生效 |
| `REVOKE` | 已撤销 |

> SQL 注释写的是 `REVOKED`，运行时状态字符串以代码枚举 **`REVOKE`** 为准。

### 1.4 公共响应类型

**JwtTokenVO**（登录 / 刷新 / 绑手机成功）

| 字段 | 类型 | 说明 |
|---|---|---|
| `accessToken` | string | 访问令牌（claims 含 `userId` / `verified` / `status` / `name`） |
| `refreshToken` | string \| null | HTTP 接口中会被置为 `null`（已写入 Cookie） |

**UserProfileVO**

| 字段 | 类型 | 说明 |
|---|---|---|
| `userId` | long | 用户 ID |
| `channel` | string | `PHONE` / `GITEE` / `GITHUB` |
| `name` | string | 昵称 |
| `avatarUrl` | string \| null | 头像 URL |
| `bio` | string \| null | 个人简介 |
| `verified` | boolean | 是否已校验 |
| `phone` | string \| null | 脱敏手机号，如 `138****5678` |

**DelegateVO**

| 字段 | 类型 | 说明 |
|---|---|---|
| `id` | long | 委托关系 ID，接受 / 撤销时放在路径里 |
| `delegatorId` | long | 代理人 ID |
| `delegatedId` | long | 被代理人 ID |
| `status` | string | 见委托状态枚举 |
| `updatedAt` | number | 最后更新时间，毫秒时间戳 |

**OauthUrlVO**

| 字段 | 类型 | 说明 |
|---|---|---|
| `authorizeUrl` | string | 浏览器跳转的授权地址 |

---

## 2. Auth — `/api/v1/auth`

控制器：`AuthController`

### 2.1 发送登录短信验证码

- **路由**：`POST /api/v1/auth/sms/codes`
- **鉴权**：匿名
- **逻辑**：校验手机号 → 发送（或 Mock）验证码
- **注意**：客户端只需提交手机号

**Request Body**

```json
{
  "phone": "13800138000"
}
```

| 字段 | 必填 | 规则 |
|---|---|---|
| `phone` | 是 | `^1\d{10}$` |

**Response `data`**：`null`

**调用示例**

```bash
curl -X POST http://localhost:8080/api/v1/auth/sms/codes \
  -H 'Content-Type: application/json' \
  -d '{"phone":"13800138000"}'
```

---

### 2.2 短信登录（注册一体）

- **路由**：`POST /api/v1/auth/sms/sessions`
- **鉴权**：匿名
- **逻辑**：校验验证码 → 按手机号登录或注册 → 签发 Token → `Set-Cookie` Refresh → JSON 返回 Access
- **注意**：保存响应中的 `accessToken`；确保后续跨域请求 `credentials` 能带上 Cookie

**Request Body**

```json
{
  "phone": "13800138000",
  "code": "123456"
}
```

| 字段 | 必填 | 规则 |
|---|---|---|
| `phone` | 是 | `^1\d{10}$` |
| `code` | 是 | 非空 |

**Response `data`**：`JwtTokenVO`（`refreshToken` 为 `null`）

同时响应头：`Set-Cookie: refresh_token=...; Path=/api/v1/auth; HttpOnly; SameSite=Lax`

```bash
curl -X POST http://localhost:8080/api/v1/auth/sms/sessions \
  -H 'Content-Type: application/json' \
  -c cookies.txt \
  -d '{"phone":"13800138000","code":"123456"}'
```

---

### 2.3 获取 OAuth 授权 URL

- **路由**：`GET /api/v1/auth/oauth/{provider}`
- **鉴权**：匿名
- **路径参数**：`provider` = `gitee` \| `github`
- **逻辑**：生成带签名 state 的第三方授权链接
- **注意**：非法 provider 返回 `10101`；需先在服务端配好对应 client-id / secret，以及 `app.oauth.callback-base-url`

**Response `data`**

```json
{
  "authorizeUrl": "https://gitee.com/oauth/authorize?..."
}
```

```bash
curl 'http://localhost:8080/api/v1/auth/oauth/gitee'
```

**前端用法**：拿到 `authorizeUrl` 后 `window.location.href = authorizeUrl`。

---

### 2.4 OAuth 回调（浏览器跳转，非 JSON API）

- **路由**：`GET /api/v1/auth/oauth/{provider}/callback`
- **鉴权**：匿名
- **Query**：`code`、`state`（由第三方带回）
- **逻辑**：校验 state → 换取用户信息 → 登录或注册 → 写 Refresh Cookie → **302** 到前端回调页，Access Token 放在 URL fragment
- **注意**：
  - 此接口给浏览器用，不要当 XHR/JSON 接口调
  - 跳转形如：`{AUTH_FRONTEND_REDIRECT}#accessToken=...`
  - fragment 不会发给服务器。前端页应从 `location.hash` 读取 Token，持久化后立刻清掉 hash

---

### 2.5 刷新 Token

- **路由**：`POST /api/v1/auth/sessions/refresh`
- **鉴权**：匿名（依赖 Cookie，不依赖 Bearer）
- **逻辑**：读取 Refresh Cookie → 校验 → 用户仍可用 → 换发双 Token → 更新 Cookie
- **注意**：无 Cookie 或无效时按未登录处理；请求需带凭证（`credentials: 'include'`）

**Request Body**：无

**Response `data`**：`JwtTokenVO`

```bash
curl -X POST http://localhost:8080/api/v1/auth/sessions/refresh -b cookies.txt -c cookies.txt
```

---

### 2.6 登出

- **路由**：`DELETE /api/v1/auth/sessions/current`
- **鉴权**：无强制登录
- **逻辑**：清除 Refresh Cookie
- **注意**：前端需同时删除本地 Access Token；已签发 Access 在过期前仍可能有效

**Response `data`**：`null`

```bash
curl -X DELETE http://localhost:8080/api/v1/auth/sessions/current -b cookies.txt -c cookies.txt
```

---

## 3. User — `/api/v1/users`

控制器：`UserController`  
除特别说明外，均需：

```http
Authorization: Bearer <accessToken>
```

### 3.1 当前用户资料

- **路由**：`GET /api/v1/users/me`
- **鉴权**：已登录
- **逻辑**：查询当前用户；手机号脱敏后返回
- **注意**：用户不存在或不可用会失败

**Response `data`**：`UserProfileVO`

```bash
curl http://localhost:8080/api/v1/users/me \
  -H 'Authorization: Bearer <accessToken>'
```

---

### 3.2 更新资料

- **路由**：`PATCH /api/v1/users/me`
- **鉴权**：已登录且已实名（`VERIFIED`）
- **逻辑**：按字段部分更新昵称 / 头像 / 简介。`null` 或省略表示不改；头像、简介传空字符串表示清空。昵称实际变化时重新签发 Token 并更新 Refresh Cookie，同时发布 `UserNameUpdatedEvent`
- **注意**：
  - 至少提交一个字段
  - 昵称去空白后非空，长度受 `app.user.max-name-length` 限制
  - 头像非空时必须是 `http` 或 `https` 地址，长度受 `app.user.max-avatar-url-length` 限制
  - 简介长度受 `app.user.max-bio-length` 限制
  - OAuth 首次注册可带入第三方头像 / 简介；之后再次登录不会覆盖用户已改内容
  - 若返回了新的 `accessToken`，前端必须替换本地旧值

**Request Body**（字段均可选，但不能全部省略）

```json
{
  "name": "飞鹿用户",
  "avatarUrl": "https://example.com/avatar.png",
  "bio": "做结构化笔记"
}
```

**Response `data`**

```json
{
  "profile": { "userId": 10000001, "name": "飞鹿用户" },
  "accessToken": "eyJ..."
}
```

未改昵称时 `accessToken` 省略。

```bash
curl -X PATCH http://localhost:8080/api/v1/users/me \
  -H 'Authorization: Bearer <accessToken>' \
  -H 'Content-Type: application/json' \
  -d '{"name":"飞鹿用户"}'
```

---

### 3.3 绑定手机号 — 发送验证码

- **路由**：`POST /api/v1/users/me/phone/codes`
- **鉴权**：已登录
- **逻辑**：与登录发码相同，用于 OAuth 用户绑定流程
- **注意**：手机号渠道用户最终绑定时会被拒绝，发码阶段仍可能发出

**Request Body**

```json
{
  "phone": "13800138000"
}
```

**Response `data`**：`null`

---

### 3.4 绑定手机号 — 提交验证码

- **路由**：`PUT /api/v1/users/me/phone`
- **鉴权**：已登录
- **逻辑**：校验验证码 → 绑定手机并标记已校验 → 重新签发 Token（verified=true）→ 更新 Refresh Cookie
- **注意**：
  - 仅 OAuth 渠道可绑定；`PHONE` 渠道会失败
  - 同渠道下手机号已被其他账号占用会失败
  - 成功后务必替换本地 Access Token

**Request Body**

```json
{
  "phone": "13800138000",
  "code": "123456"
}
```

**Response `data`**：`JwtTokenVO`

---

### 3.5 注销自己的账号

- **路由**：`DELETE /api/v1/users/me`
- **鉴权**：已登录
- **逻辑**：物理删除当前用户记录，并发布 `UserDeletedEvent`；各 Service 异步处理波及数据（如删除全部代理关系），并清除 Refresh Cookie
- **注意**：
  - 与管理员「禁用」不同：注销是删除账号，不是改 `status`
  - 删除后同渠道身份可重新注册
  - 前端应同时清除本地 Access Token
  - 代理关系物理删除为事务提交后的异步副作用

**Request Body**：无

```bash
curl -X DELETE http://localhost:8080/api/v1/users/me \
  -H 'Authorization: Bearer <accessToken>' \
  -c cookies.txt -b cookies.txt
```

---

## 3A. 管理端接口

### 3A.1 禁用账户

- **路由**：`POST /api/v1/admin/users/{userId}/disable`
- **鉴权**：已登录且当前用户 ID 在 `app.user.admin-ids` 中（`ADMIN`）；非管理员返回 **HTTP 403**
- **逻辑**：将目标用户 `status` 置为禁用（`0`），并发布 `UserDisabledEvent`；委托撤销等波及操作由各 Service 异步监听处理
- **注意**：
  - 已禁用则幂等成功（不再发事件）
  - 已签发的 Access Token 在过期前仍可能可用；登录与 refresh 会立即拒绝
  - 委托关系撤销为事务提交后的异步副作用，接口返回时可能尚未完成

**路径参数**：`userId` 为要禁用的目标用户。无请求体。

**Response `data`**：`null`

```bash
curl -X POST http://localhost:8080/api/v1/admin/users/10000001/disable \
  -H 'Authorization: Bearer <adminAccessToken>'
```

---

### 3A.2 待发布图集列表

- **路由**：`GET /api/v1/admin/atlases`
- **鉴权**：`ADMIN`
- **逻辑**：分页查询 `status=PENDING` 的图集（不受 `visible` 限制）；可附带 `keyword` / `tags` / 分页参数
- **注意**：服务端强制 `status=PENDING`，请求体中的 status 会被覆盖

**Query**（均可选）：`keyword`、`tags`、`page`、`pageSize`、`orderBy`、`isAsc`

**Response `data`**：`PageVO<AtlasVO>`

```bash
curl 'http://localhost:8080/api/v1/admin/atlases?page=1&pageSize=20' \
  -H 'Authorization: Bearer <adminAccessToken>'
```

---

### 3A.3 批准发布图集

- **路由**：`POST /api/v1/admin/atlases/{atlasId}/approval`
- **鉴权**：`ADMIN`
- **逻辑**：仅 `PENDING` → `PUBLISHED`，并置 `visible=1`；非待审状态失败（`40402`）
- **注意**：成功后对外列表/详情可读（在可见规则下）

**路径参数**：`atlasId`。无请求体。

**Response `data`**：`null`

```bash
curl -X POST http://localhost:8080/api/v1/admin/atlases/1/approval \
  -H 'Authorization: Bearer <adminAccessToken>'
```

---

## 4. Delegate — `/api/v1/delegations`

控制器：`DelegationController`  
查询需已登录；发起 / 接受 / 撤销需已实名。

### 4.1 查询代理关系

- **路由**：`GET /api/v1/delegations`
- **逻辑**：按身份（我代理的 / 代理我的）列出关系；`status` 为空则不过滤状态
- **注意**：`relation` 必填

**Query**

| 字段 | 必填 | 说明 |
|---|---|---|
| `relation` | 是 | `DELEGATOR` \| `DELEGATED` |
| `status` | 否 | 可重复：`status=PENDING&status=ACCEPTED`；省略 = 全部 |

```bash
curl 'http://localhost:8080/api/v1/delegations?relation=DELEGATOR&status=PENDING&status=ACCEPTED' \
  -H 'Authorization: Bearer <accessToken>'
```

**Response `data`**：`DelegateVO[]`

---

### 4.2 发起代理

- **路由**：`POST /api/v1/delegations`
- **逻辑**：当前用户（代理人）向 `delegatedUserId`（被代理人）发起代理；已存在 PENDING/ACCEPTED 则幂等；若为 REVOKE 则重新置为 PENDING
- **注意**：不能对自己发起；对方须存在、可用且已实名

**Request Body**

```json
{
  "delegatedUserId": 10000001
}
```

**Response `data`**：`DelegateVO`

---

### 4.3 接受代理

- **路由**：`PUT /api/v1/delegations/{id}/acceptance`
- **逻辑**：当前用户作为被代理人，接受路径中的 PENDING 关系
- **注意**：`id` 是委托关系 ID，不是对方 userId

**Response `data`**：`DelegateVO`

---

### 4.4 撤销代理

- **路由**：`DELETE /api/v1/delegations/{id}`
- **逻辑**：关系双方均可撤销；PENDING 或 ACCEPTED → REVOKE
- **注意**：关系不存在、当前用户不是当事人、或已经是 REVOKE 时失败

**Response `data`**：`DelegateVO`

---

## 5. 前端调用清单（速查）

| 场景 | 方法 | 路径 | Token | Cookie |
|---|---|---|---|---|
| 发登录短信 | POST | `/api/v1/auth/sms/codes` | 否 | 否 |
| 短信登录 | POST | `/api/v1/auth/sms/sessions` | 否 | 写 |
| OAuth 授权 URL | GET | `/api/v1/auth/oauth/{gitee\|github}` | 否 | 否 |
| OAuth 回调 | GET | `/api/v1/auth/oauth/{provider}/callback` | 否（浏览器） | 写 |
| 刷新 | POST | `/api/v1/auth/sessions/refresh` | 否 | 读/写 |
| 登出 | DELETE | `/api/v1/auth/sessions/current` | 否 | 清 |
| 我的资料 | GET | `/api/v1/users/me` | 是 | 否 |
| 改资料 | PATCH | `/api/v1/users/me` | 是（已实名） | 改昵称时写 |
| 绑手机发码 | POST | `/api/v1/users/me/phone/codes` | 是 | 否 |
| 绑手机提交 | PUT | `/api/v1/users/me/phone` | 是 | 写 |
| 注销账号 | DELETE | `/api/v1/users/me` | 是 | 清 |
| 管理员禁用 | POST | `/api/v1/admin/users/{userId}/disable` | 是（ADMIN） | 否 |
| 待发布图集 | GET | `/api/v1/admin/atlases` | 是（ADMIN） | 否 |
| 批准发布 | POST | `/api/v1/admin/atlases/{atlasId}/approval` | 是（ADMIN） | 否 |
| 查委托 | GET | `/api/v1/delegations` | 是 | 否 |
| 发起委托 | POST | `/api/v1/delegations` | 是（已实名） | 否 |
| 接受委托 | PUT | `/api/v1/delegations/{id}/acceptance` | 是（已实名） | 否 |
| 撤销委托 | DELETE | `/api/v1/delegations/{id}` | 是（已实名） | 否 |

### TypeScript 类型草稿（便于前端 AI 生成客户端）

```ts
type ApiResult<T> = { code: number; message: string; data: T };

type JwtTokenVO = {
  accessToken: string;
  refreshToken: string | null;
};

type UserProfileVO = {
  userId: number;
  channel: 'PHONE' | 'GITEE' | 'GITHUB';
  name: string;
  avatarUrl: string | null;
  bio: string | null;
  verified: boolean;
  phone: string | null;
};

type DelegateVO = {
  id: number;
  delegatorId: number;
  delegatedId: number;
  status: 'PENDING' | 'ACCEPTED' | 'REVOKE';
  updatedAt: number;
};

type DelegateRelation = 'DELEGATOR' | 'DELEGATED';
```
