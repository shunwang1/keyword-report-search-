# 前端对接 API 文档

## 1. 基础信息
- Base URL: `http://localhost:8080`
- 统一前缀: `/api/v1`
- 认证方式: 请求头 `token: <JWT>`
- 返回结构:

```json
{
  "code": 1,
  "msg": "查询成功",
  "data": {},
  "traceId": "..."
}
```

## 2. 枚举与约定

### 2.1 报告状态 `status`
- `1001`: `PENDING`
- `1002`: `APPROVED`
- `1003`: `REJECTED`

### 2.2 用户角色 `securityLevel`
- `0`: admin
- `1`: 普通用户
- `2`: 其他角色（系统允许创建）

### 2.3 用户状态 `status`
- `1`: valid
- `0`: invalid/frozen

### 2.4 部门 `departmentId`
- `0`
- `1`

## 3. 鉴权模块 `/api/v1/auth`

### 3.1 登录
- `POST /api/v1/auth/login`
- 无需 token
- Body(JSON):

```json
{
  "username": "w1234567789",
  "password": "123456"
}
```

- 成功 `data` 为 JWT 字符串。

### 3.2 退出登录
- `POST /api/v1/auth/loginOut`
- 无需 token（后端无状态，前端删除本地 token 即可）

### 3.3 管理员新增用户
- `POST /api/v1/auth/users/add`
- 需要 admin token
- Body(JSON):

```json
{
  "username": "u_test_01",
  "password": "12345678",
  "departmentId": 1,
  "securityLevel": 2
}
```

- 规则:
  - `departmentId` 只能 `0/1`
  - `securityLevel` 只能 `0/1/2`
  - 密码后端用 BCrypt 加密存库

### 3.4 管理员修改用户权限
- `PATCH /api/v1/auth/users/{id}/security-level?securityLevel=0|1`
- 需要 admin token
- 规则:
  - 只能改“别人”，不能改自己
  - 允许 `1 -> 0`
  - 禁止 `0 -> 1`

### 3.5 管理员修改用户状态
- `PATCH /api/v1/auth/users/{id}/status?status=0|1`
- 需要 admin token
- 规则:
  - 只能改“别人”，不能改自己
  - 仅可修改普通用户(`securityLevel=1`)的状态

### 3.6 管理员查询所有用户
- `GET /api/v1/auth/users/query`
- 需要 admin token
- 返回字段:
  - `username`
  - `securityLevel`
  - `departmentId`

- 返回示例:

```json
[
  {
    "username": "admin01",
    "securityLevel": 0,
    "departmentId": 1
  },
  {
    "username": "user01",
    "securityLevel": 1,
    "departmentId": 0
  }
]
```

## 4. 报告模块

### 4.1 上传报告
- `POST /api/v1/reports/upload`
- 兼容旧路径:
  - `POST /api/v1/upload`
  - `POST /api/v1/reports/upl1oad`
- `Content-Type: multipart/form-data`
- 需要 token
- 表单参数:
  - `file` (File, 必填)
  - `category` (Long, 必填)
  - `modelSpec` (String, 必填)
  - `componentCategory` (String, 必填)
  - `manufacturerName` (String, 可选)
  - `batchNumber` (String, 可选)

- 规则:
  - 文件名重复会返回冲突错误
  - 默认 `status=1001`
  - 上传 `pdf` 时，直接将原文件作为预览文件
  - 上传 `doc/docx` 时，后端会尝试转成 PDF 并写入 `FILE_PATH_PDF`
  - 如果 Word 转 PDF 失败，上传仍然成功，但该文件可能暂时不能预览，只能下载原文件

### 4.2 报告搜索（分页）
- `POST /api/v1/reports/search`
- 需要 token
- 参数（`x-www-form-urlencoded`）:
  - `category` (Long, 必填)
  - `keyword` (可选，可传多个)
  - `componentCategory` (可选)
  - `manufacturerName` (可选)
  - `manufacturer` (可选，兼容字段)
  - `manufacture` (可选，兼容字段)
  - `modelSpec` (可选)
  - `batchNumber` (可选)
  - `page` (可选，默认 1)
  - `pageSize` (可选，默认 15，最大 15)

- 返回 `data`:

```json
{
  "page": 2,
  "pageSize": 15,
  "total": 43,
  "records": [
    {
      "id": 123,
      "fileName": "xxx.docx",
      "category": 1,
      "componentCategory": "光耦合器",
      "manufacturerName": "某厂家",
      "modelSpec": "JFGH315J",
      "batchNumber": "2024-3-12（2404）",
      "fileType": 2,
      "uploadTime": "...",
      "status": 1001
    }
  ]
}
```

### 4.3 按状态查询报告
- `GET /api/v1/reports/status?status=1001`
- 需要 token

### 4.4 下载报告文件
- `GET /api/v1/reports/file?id=123`
- 需要 token
- 返回二进制文件流，响应头带下载文件名。
- 前端按 `blob` 接收。

### 4.5 预览报告文件（统一返回 PDF）
- `GET /api/v1/reports/preview?id=123`
- 需要 token
- 返回 PDF 二进制流，响应头为 `inline`
- 适合前端在 `iframe/embed/blob` 中展示

- 规则:
  - 原文件是 `pdf`：直接返回 PDF
  - 原文件是 `doc/docx`：优先读取数据库中的 `FILE_PATH_PDF`
  - 如果 `FILE_PATH_PDF` 为空，后端会再尝试现场生成一次 PDF
  - 如果仍生成失败，返回错误信息，前端应提示“当前文件暂不可预览，请下载原文件”

### 4.6 删除报告
- `DELETE /api/v1/reports/{id}`
- 需要 admin token
- 删除内容:
  - `REPORTS` 主记录
  - `REPORT_KEYWORD_REL` 对应关系
  - 本地原文件
  - 生成的 PDF 预览文件（如果存在）

### 4.7 修改报告状态
- `PATCH /api/v1/reports/{id}/status?status=1001|1002|1003`
- 需要 token

## 5. 关键词模块

### 5.1 按 category 查询关键词
- `GET /api/v1/keywords/query?category=1`
- 需要 token

### 5.2 新增关键词
- `POST /api/v1/keywords/add?category=1&keyword=门驱动光电耦合器`
- 需要 admin token
- 说明:
  - 唯一约束冲突（同 `keyword+category`）会被忽略，不报错

### 5.3 删除关键词
- `DELETE /api/v1/keywords/delete?category=1&keyword=门驱动光电耦合器`
- 需要 admin token
- 删除内容:
  - `KEYWORD_DICTIONARY` 对应关键词
  - `REPORT_KEYWORD_REL` 中该关键词关联记录

### 5.4 更新关键词
- `PATCH /api/v1/keywords/update`
- 需要 admin token
- 参数（`x-www-form-urlencoded`）:
  - `category` (必填)
  - `oldKeyword` (必填)
  - `newKeyword` (必填)

- 示例:

```bash
curl --location --request PATCH 'http://localhost:8080/api/v1/keywords/update' \
  --header 'token: 你的JWT' \
  --header 'Content-Type: application/x-www-form-urlencoded' \
  --data-urlencode 'category=1' \
  --data-urlencode 'oldKeyword=旧关键词' \
  --data-urlencode 'newKeyword=新关键词'
```

- 规则:
  - 旧关键词不存在时返回 `404`
  - 更新后若与已有 `keyword + category` 冲突，返回 `409`
  - 更新成功后后端会刷新该类目的关键词缓存

## 6. 常见错误码
- `400`: 参数错误
- `401`: 未登录/会话失效
- `403`: 无权限
- `404`: 资源不存在
- `409`: 资源冲突（如文件名重复、用户名重复）
- `500`: 服务器内部异常
- `40302`: 账号冻结
- `40102`: 凭证错误

## 7. 前端注意事项
- 除 `/auth/login`、`/auth/loginOut` 外，默认都带 `token`。
- 上传文件时不要手动写 `Content-Type`，让浏览器/Postman 自动带 `multipart boundary`。
- `reports/search` 第二页示例: `page=2&pageSize=15`。
- 建议前端记录并展示 `traceId`，便于后端排查日志。
