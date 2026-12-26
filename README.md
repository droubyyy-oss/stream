# NemoStream

تطبيق أندرويد لمشاهدة المحتوى عن طريق الإضافات، مبني على [CloudStream](https://github.com/recloudstream/cloudstream).

## التثبيت

1. نزّل ملف APK من صفحة [Releases](https://github.com/droubyyy-oss/stream/releases).
2. افتحه على الموبايل واسمح بالتثبيت من هذا المصدر.

## الإضافات

مستودع [Cloud](https://github.com/droubyyy-oss/Cloud) موجود في التطبيق جاهزًا، وإضافاته تُثبَّت تلقائيًا عند التشغيل:

```
https://raw.githubusercontent.com/droubyyy-oss/Cloud/builds/repo.json
```

لإضافة مستودعات أخرى: **الإعدادات ← الإضافات ← إضافة مستودع**.

## البناء

كل تعديل على فرع `main` يبني نسخة جديدة وينشرها في Releases.

لكي تُثبَّت النسخ الجديدة فوق القديمة، يحتاج البناء إلى مفتاح توقيع ثابت في
**Settings ← Secrets and variables ← Actions**:

| الاسم | القيمة |
|---|---|
| `KEYSTORE_BASE64` | ملف المفتاح بصيغة base64، واسم المفتاح داخله `nemostream` |
| `KEYSTORE_PASSWORD` | كلمة مرور المفتاح |

بدونهما يُستخدم مفتاح مؤقت، ويجب حذف النسخة القديمة قبل تثبيت الجديدة.

## الرخصة

NemoStream نسخة معدّلة من CloudStream، وكلاهما برخصة [GPL-3.0](LICENSE). الحقوق الأصلية لمطوّري CloudStream، والتعديلات ظاهرة في تاريخ هذا المستودع. المشروع غير تابع لفريق CloudStream.
