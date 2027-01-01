# عقد الـ API لتطبيق EditFastPro (API Contract v1.0)

> هذا الملف هو **نقطة الالتقاء** بين واجهة الموبايل (`Android / Jetpack Compose`) والسيرفر (`Backend`).
> جميع النماذج (DTOs) في [ApiModels.kt](app/src/main/java/com/editfastpro/app/data/model/ApiModels.kt) مطابقة حرفياً لحقول JSON أدناه.

## الإعدادات العامة (Base Config)
- **Base URL**: `https://api.editfastpro.com/v1` (يُعدَّل من `RemoteEditFastProApiService.kt`)
- **Headers**:
  - `Content-Type: application/json` (ما عدا رفع الملفات `multipart/form-data`)
  - `Authorization: Bearer <TOKEN>` (اختياري أثناء التطوير)
  - `Accept-Language: ar`
- **صيغة الأخطاء الموحدة**:
```json
{
  "error": {
    "code": "INVALID_VIDEO_FORMAT",
    "message": "صيغة الفيديو غير مدعومة، يرجى رفع MP4 أو MOV",
    "details": {}
  }
}
```

---

## 1. رفع الفيديو وإنشاء مشروع
### `POST /projects/upload`
- **النوع**: `multipart/form-data`
- **الحقول**:
  - `file`: ملف الفيديو (`mp4` / `mov` / `webm`)
  - `title`: اسم المشروع (مثال: `"ريلز شرح التسويق"`)
  - `aspect_ratio`: `"9:16"` | `"16:9"` | `"1:1"` | `"4:5"`

#### Response `201 Created`
```json
{
  "project_id": "proj_9f2a1c",
  "title": "ريلز شرح التسويق",
  "status": "uploaded",
  "video_url": "https://cdn.editfastpro.com/uploads/proj_9f2a1c/source.mp4",
  "thumbnail_url": "https://cdn.editfastpro.com/uploads/proj_9f2a1c/thumb.jpg",
  "duration_ms": 42500,
  "width": 1080,
  "height": 1920,
  "fps": 30,
  "aspect_ratio": "9:16",
  "created_at": "2027-01-01T12:00:00Z"
}
```

---

## 2. جلب المشاريع الأخيرة
### `GET /projects?limit=20&offset=0`
#### Response `200 OK`
```json
{
  "items": [
    {
      "project_id": "proj_9f2a1c",
      "title": "ريلز شرح التسويق",
      "status": "ready",
      "video_url": "https://cdn.editfastpro.com/uploads/proj_9f2a1c/source.mp4",
      "thumbnail_url": "https://cdn.editfastpro.com/uploads/proj_9f2a1c/thumb.jpg",
      "duration_ms": 42500,
      "width": 1080,
      "height": 1920,
      "fps": 30,
      "aspect_ratio": "9:16",
      "created_at": "2027-01-01T12:00:00Z"
    }
  ],
  "total": 1
}
```

---

## 3. توليد الكابشن العربي تلقائياً (Auto Captions)
### `POST /projects/{project_id}/captions/generate`
#### Request Body
```json
{
  "language": "ar",
  "dialect": "auto",
  "max_words_per_line": 4,
  "include_punctuation": true,
  "enable_diacritics": false,
  "highlight_keywords": true
}
```
> قيم `dialect`: `"auto"` | `"egyptian"` | `"gulf"` | `"levantine"` | `"msa"`

#### Response `200 OK`
```json
{
  "project_id": "proj_9f2a1c",
  "language": "ar",
  "segments": [
    {
      "id": "cap_1",
      "start_ms": 0,
      "end_ms": 2400,
      "text": "أهلاً بكم في EditFastPro",
      "highlighted_words": ["EditFastPro"],
      "confidence": 0.96
    },
    {
      "id": "cap_2",
      "start_ms": 2400,
      "end_ms": 5800,
      "text": "اصنع فيديوهات احترافية بكابشن عربي في ثوانٍ",
      "highlighted_words": ["احترافية", "ثوانٍ"],
      "confidence": 0.94
    }
  ]
}
```

---

## 4. حفظ وتعديل إعدادات الكابشن العربي
### `PUT /projects/{project_id}/captions`
#### Request Body
```json
{
  "style": {
    "font_family": "Cairo",
    "font_size_sp": 28,
    "font_weight": "bold",
    "text_color_hex": "#FFFFFF",
    "highlight_color_hex": "#FF4D8D",
    "background_color_hex": "#80000000",
    "position": "bottom",
    "alignment": "center",
    "animation": "word_pop",
    "rtl": true,
    "show_shadow": true
  },
  "segments": [
    {
      "id": "cap_1",
      "start_ms": 0,
      "end_ms": 2400,
      "text": "أهلاً بكم في EditFastPro",
      "highlighted_words": ["EditFastPro"],
      "confidence": 0.96
    }
  ]
}
```
> قيم `position`: `"top"` | `"center"` | `"bottom"`  
> قيم `animation`: `"none"` | `"fade"` | `"word_pop"` | `"typewriter"` | `"slide_up"` | `"karaoke_glow"`

#### Response `200 OK`
```json
{
  "project_id": "proj_9f2a1c",
  "saved": true,
  "updated_at": "2027-01-01T12:05:00Z"
}
```

---

## 5. جلب قوالب الموشن جرافيك العربي
### `GET /motion/templates?category=all`
> قيم `category`: `"all"` | `"kinetic_text"` | `"lower_third"` | `"callout"` | `"transition"` | `"emoji_burst"`

#### Response `200 OK`
```json
{
  "templates": [
    {
      "id": "mot_arabic_kinetic_1",
      "name": "عنوان حركي عصري",
      "category": "kinetic_text",
      "preview_url": "https://cdn.editfastpro.com/templates/kinetic_1.webp",
      "duration_ms": 2500,
      "is_pro": false,
      "default_primary_hex": "#7C5CFF",
      "default_secondary_hex": "#00E5FF"
    }
  ]
}
```

---

## 6. حفظ إعدادات المونتاج والموشن
### `PUT /projects/{project_id}/timeline`
#### Request Body
```json
{
  "trim_start_ms": 0,
  "trim_end_ms": 42500,
  "playback_speed": 1.0,
  "aspect_ratio": "9:16",
  "volume": 1.0,
  "auto_enhance_audio": true,
  "background_music_volume": 0.2,
  "motion_layers": [
    {
      "id": "layer_1",
      "template_id": "mot_arabic_kinetic_1",
      "start_ms": 500,
      "end_ms": 3000,
      "title_text": "خطوات النجاح",
      "subtitle_text": "دليلك السريع",
      "primary_color_hex": "#7C5CFF",
      "secondary_color_hex": "#00E5FF",
      "intensity": 0.85,
      "position": "center"
    }
  ]
}
```

#### Response `200 OK`
```json
{
  "project_id": "proj_9f2a1c",
  "saved": true,
  "preview_url": "https://cdn.editfastpro.com/previews/proj_9f2a1c/draft.mp4"
}
```

---

## 7. بدء التصدير النهائي (Export Job)
### `POST /projects/{project_id}/export`
#### Request Body
```json
{
  "resolution": "1080p",
  "fps": 30,
  "codec": "h264",
  "bitrate_mbps": 12,
  "burn_captions": true,
  "include_motion": true,
  "include_watermark": false,
  "audio_preset": "voice_boost"
}
```
> قيم `resolution`: `"720p"` | `"1080p"` | `"4k"`  
> قيم `codec`: `"h264"` | `"h265"`  
> قيم `audio_preset`: `"original"` | `"voice_boost"` | `"podcast"` | `"cinematic"`

#### Response `202 Accepted`
```json
{
  "job_id": "job_88ab44",
  "project_id": "proj_9f2a1c",
  "status": "queued",
  "progress_percent": 0,
  "current_stage": "جارٍ تجهيز الملف...",
  "download_url": null,
  "file_size_bytes": null,
  "estimated_seconds_left": 25
}
```

---

## 8. متابعة حالة التصدير (Polling Status)
### `GET /exports/{job_id}`
#### Response `200 OK`
```json
{
  "job_id": "job_88ab44",
  "project_id": "proj_9f2a1c",
  "status": "completed",
  "progress_percent": 100,
  "current_stage": "اكتمل التصدير",
  "download_url": "https://cdn.editfastpro.com/exports/job_88ab44/final.mp4",
  "file_size_bytes": 28450120,
  "estimated_seconds_left": 0
}
```
> قيم `status`: `"queued"` | `"processing"` | `"rendering_captions"` | `"rendering_motion"` | `"encoding"` | `"completed"` | `"failed"`

---

## كيفية استبدال الـ Placeholders في التطبيق
افتح [AppContainer.kt](app/src/main/java/com/editfastpro/app/data/api/AppContainer.kt) وبدّل:
```kotlin
val apiService: EditFastProApiService = FakeEditFastProApiService()
```
إلى:
```kotlin
val apiService: EditFastProApiService = RemoteEditFastProApiService(
    baseUrl = "https://YOUR_BACKEND_DOMAIN/v1"
)
```
بعد تنفيذ الدوال في `RemoteEditFastProApiService.kt` باستخدام Retrofit أو OkHttp.
