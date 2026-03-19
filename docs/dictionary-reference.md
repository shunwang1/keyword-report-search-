# 字典汇总（前后端对齐）

> 生成时间：2026-03-08
> 来源：`src/main/java/cn/caep/jiuyuanreportkeywordfiltersearch/Dictionary`

## 1. ResponseCode（通用响应码）
来源文件：`src/main/java/cn/caep/jiuyuanreportkeywordfiltersearch/Dictionary/ResponseCode.java`

| 常量名 | 值 | 说明 |
|---|---:|---|
| `SUCCESS` | 1 | 成功 |
| `FAILURE` | 0 | 失败 |
| `BAD_REQUEST` | 400 | 参数错误 |
| `UNAUTHORIZED` | 401 | 未登录/会话失效 |
| `FORBIDDEN` | 403 | 无权限 |
| `NOT_FOUND` | 404 | 资源不存在 |
| `CONFLICT` | 409 | 资源冲突 |
| `INTERNAL_ERROR` | 500 | 服务器异常 |
| `FROZEN_ACCOUNT` | 40302 | 账号冻结 |
| `CREDENTIAL_ERROR` | 40102 | 账号/密码错误 |

## 2. AccountCode（账户相关）
来源文件：`src/main/java/cn/caep/jiuyuanreportkeywordfiltersearch/Dictionary/AccountCode.java`

| 常量名 | 值 | 说明 |
|---|---:|---|
| `DEPARTMENT_EXAMPLE_00` | 0 | 部门代码示例 0 |
| `DEPARTMENT_EXAMPLE_01` | 1 | 部门代码示例 1 |
| `VALID` | 1 | 用户有效状态 |
| `FROZEN` | 0 | 用户冻结/无效状态 |

## 3. ReportCode（报告类型与状态）
来源文件：`src/main/java/cn/caep/jiuyuanreportkeywordfiltersearch/Dictionary/ReportCode.java`

### 3.1 报告类别（`category`）
| 常量名 | 值 | 说明 |
|---|---:|---|
| `REPORT_DPA` | 1 | DPA 报告 |
| `REPORT_TEST` | 2 | 测试报告 |
| `REPORT_FA` | 3 | FA 报告 |
| `REPORT_CA` | 4 | CA 报告 |
| `REPORT_TEST_SECONDARY` | 5 | 二次测试报告 |
| `REPORT_CUSTOMIZED` | 6 | 定制报告 |

### 3.2 报告状态（`status`）
| 常量名 | 值 | 说明 |
|---|---:|---|
| `PENDING` | 1001 | 待处理 |
| `APPROVED` | 1002 | 已通过 |
| `REJECTED` | 1003 | 已拒绝 |

## 4. 前端使用建议
- `status` 建议统一从 `ReportCode` 状态映射，不要在前端写魔法数字。
- 用户状态切换建议只使用 `AccountCode.VALID/FROZEN` 对应值 `1/0`。
- 错误处理时优先读取 `code`，并展示 `msg`；保留 `traceId` 便于后端排查。
