# MindTrack 标签系统接口设计文档

## 一、标签管理接口

### 1.1 获取标签列表
```
GET /api/tags
```

**请求参数:**
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| patientId | Long | 是 | 患者ID |
| type | String | 否 | 标签类型: TRIGGER/EMOTION/BEHAVIOR |

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "type": "TRIGGER",
      "name": "亲密关系冲突",
      "isSystem": true,
      "patientId": null,
      "createTime": "2024-01-01 00:00:00"
    },
    {
      "id": 100,
      "type": "TRIGGER",
      "name": "自定义诱因",
      "isSystem": false,
      "patientId": 1,
      "createTime": "2024-01-15 10:30:00"
    }
  ]
}
```

**说明:** 返回系统标签 + 该患者的自定义标签

---

### 1.2 创建自定义标签
```
POST /api/tags
```

**请求体:**
```json
{
  "patientId": 1,
  "type": "TRIGGER",
  "name": "新诱因标签"
}
```

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 101,
    "type": "TRIGGER",
    "name": "新诱因标签",
    "isSystem": false,
    "patientId": 1
  }
}
```

---

### 1.3 更新标签名称
```
PUT /api/tags/{id}
```

**请求体:**
```json
{
  "name": "修改后的标签名"
}
```

**说明:** 仅允许修改用户自定义标签，系统标签不可修改

---

### 1.4 删除标签
```
DELETE /api/tags/{id}
```

**说明:** 
- 仅允许删除用户自定义标签
- 删除标签时，关联的 episode_tag 记录也会被删除
- 已使用过的标签删除后，历史记录中的标签信息将丢失

---

## 二、发作记录接口改造

### 2.1 创建发作记录 (改造)
```
POST /api/patients/{patientId}/episodes
```

**请求体:**
```json
{
  "recorderType": "self",
  "episodeTime": "2024-01-15 14:30:00",
  "intensity": 3,
  "duration": "10-30min",
  "triggerIds": [1, 2, 101],
  "emotionIds": [11, 12],
  "behaviorIds": [21, 22, 23],
  "description": "描述内容"
}
```

**说明:** 
- 使用 `triggerIds`、`emotionIds`、`behaviorIds` 替代原来的字符串数组
- 传入标签ID列表

---

### 2.2 更新发作记录 (改造)
```
PUT /api/patients/{patientId}/episodes/{episodeId}
```

**请求体:** 同创建接口

---

### 2.3 获取发作记录详情 (改造)
```
GET /api/patients/{patientId}/episodes/{episodeId}
```

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "patientId": 1,
    "recorderType": "self",
    "episodeTime": "2024-01-15 14:30:00",
    "intensity": 3,
    "duration": "10-30min",
    "triggers": [
      {"id": 1, "name": "亲密关系冲突"},
      {"id": 2, "name": "工作压力"}
    ],
    "emotions": [
      {"id": 11, "name": "易怒"},
      {"id": 12, "name": "焦虑"}
    ],
    "behaviors": [
      {"id": 21, "name": "指责他人"}
    ],
    "description": "描述内容"
  }
}
```

**说明:** 返回完整的标签对象，包含 id 和 name

---

### 2.4 获取发作记录列表 (改造)
```
GET /api/patients/{patientId}/episodes
```

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "records": [...],
    "total": 100,
    "current": 1,
    "size": 20
  }
}
```

---

## 三、统计分析接口改造

### 3.1 获取分析数据 (改造)
```
GET /api/patients/{patientId}/analysis
```

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "totalEpisodes": 50,
    "avgIntensity": 3.2,
    "hourlyDistribution": [...],
    "triggerStats": [
      {"id": 1, "name": "亲密关系冲突", "count": 15, "percentage": 30.0},
      {"id": 2, "name": "工作压力", "count": 10, "percentage": 20.0}
    ],
    "emotionStats": [
      {"id": 11, "name": "易怒", "count": 20, "percentage": 40.0},
      {"id": 12, "name": "焦虑", "count": 15, "percentage": 30.0}
    ],
    "behaviorStats": [
      {"id": 21, "name": "指责他人", "count": 12, "percentage": 24.0}
    ],
    "intensityDistribution": [...]
  }
}
```

**说明:** 
- 所有统计基于 tag 表动态计算
- 返回标签的 id 和 name
- 按出现次数降序排列

---

## 四、枚举接口 (保留但简化)

### 4.1 获取枚举值
```
GET /api/enums
```

**响应示例:**
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "recorderTypes": [
      {"value": "self", "label": "本人"},
      {"value": "partner", "label": "伴侣/家人"}
    ],
    "durations": ["<10min", "10-30min", "30min-1h", "1-2h", ">2h"]
  }
}
```

**说明:** 
- 移除 triggers、emotionTypes、behaviors 枚举
- 这些标签通过标签接口获取

---

## 五、数据库设计说明

### 5.1 tag 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| type | VARCHAR(20) | TRIGGER/EMOTION/BEHAVIOR |
| name | VARCHAR(50) | 标签名称 |
| is_system | TINYINT | 0-用户自定义, 1-系统预置 |
| patient_id | BIGINT | 所属患者(系统标签为NULL) |
| create_time | DATETIME | 创建时间 |
| update_time | DATETIME | 更新时间 |

### 5.2 episode_tag 表
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| episode_id | BIGINT | 发作记录ID |
| tag_id | BIGINT | 标签ID |
| create_time | DATETIME | 创建时间 |

### 5.3 查询逻辑
- 获取标签: `WHERE (is_system = 1 OR patient_id = ?) AND type = ?`
- 统计分析: JOIN episode_tag 和 tag 表进行 GROUP BY 统计
