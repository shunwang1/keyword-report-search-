# 用户管理与报告预览接口说明

## 基础信息

- Base URL: `http://localhost:8080`
- 统一前缀: `/api/v1`
- 认证方式: 请求头 `token: <JWT>`
- 用户角色:
  - `0`: admin
  - `1`: 普通用户
  - `2`: 其他角色

## 1. 查询所有用户

- 接口: `GET /api/v1/auth/users/query`
- 权限: `admin`

请求头:

```http
token: <JWT>
```

返回字段:

- `username`
- `securityLevel`
- `departmentId`

返回示例:

```json
{
  "code": 1,
  "msg": "查询成功",
  "data": [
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
  ],
  "traceId": null
}
```

## 2. 修改用户权限

- 接口: `PATCH /api/v1/auth/users/{id}/security-level?securityLevel=0|1`
- 权限: `admin`

规则:

- 只能改别人，不能改自己
- 允许 `1 -> 0`
- 禁止 `0 -> 1`

请求示例:

```bash
curl --location --request PATCH 'http://localhost:8080/api/v1/auth/users/2/security-level?securityLevel=0' \
  --header 'token: 你的JWT'
```

## 3. 冻结/解冻用户

- 接口: `PATCH /api/v1/auth/users/{id}/status?status=0|1`
- 权限: `admin`

规则:

- 只能改别人，不能改自己
- 仅可修改普通用户（`securityLevel=1`）
- `status=0` 表示冻结
- `status=1` 表示恢复

请求示例:

```bash
curl --location --request PATCH 'http://localhost:8080/api/v1/auth/users/2/status?status=0' \
  --header 'token: 你的JWT'
```

## 4. 预览报告

- 接口: `GET /api/v1/reports/preview?id={reportId}`
- 权限: 已登录用户
- 返回类型: `PDF` 二进制流

后端规则:

- 原文件是 `pdf` 时，直接返回 PDF
- 原文件是 `doc/docx` 时，优先读取已生成的 PDF
- 如果数据库里没有可用 PDF，后端会现场再尝试生成一次
- 如果仍失败，后端返回错误，前端应提示“当前文件暂不可预览，请下载原文件”

请求示例:

```bash
curl --location 'http://localhost:8080/api/v1/reports/preview?id=1' \
  --header 'token: 你的JWT'
```

## 5. 前端预览实现要求

- 必须按 `blob` 接收响应
- 再将 `blob` 转成 `blob URL`
- 用 `iframe`、`embed` 或新窗口展示

`axios` 示例:

```js
const res = await axios.get('http://localhost:8080/api/v1/reports/preview', {
  params: { id: reportId },
  headers: { token },
  responseType: 'blob'
});

const url = window.URL.createObjectURL(
  new Blob([res.data], { type: 'application/pdf' })
);

window.open(url);
```

注意:

- 不要直接把 `/api/v1/reports/preview?id=1` 写到 `iframe src`
- 因为当前鉴权依赖自定义请求头 `token`
- `iframe` 不能自己带这个 header
- 正确做法是前端先请求拿到 `blob`，再生成 `blob URL`
