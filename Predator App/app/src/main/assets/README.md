# 📁 Assets Folder - Simple Guide

## Where to Put Your Files:

```
app/src/main/assets/
├── images/          ← Put your images here (PNG, JPG)
├── icons/           ← Put your icons here
├── data/            ← Put JSON/config files here
└── fonts/           ← Put custom fonts here
```

## 🎯 Quick Start:

1. **Add Images:** Drop PNG/JPG files into `images/` folder
2. **Add Icons:** Drop icon files into `icons/` folder
3. **Add Data:** Drop JSON files into `data/` folder
4. **Add Fonts:** Drop .ttf/.otf files into `fonts/` folder

## 💻 How to Use in Code:

### Load an Image:
```kotlin
val inputStream = context.assets.open("images/logo.png")
val bitmap = BitmapFactory.decodeStream(inputStream)
```

### Read JSON:
```kotlin
val json = context.assets.open("data/config.json")
    .bufferedReader()
    .use { it.readText() }
```

### Load Font:
```kotlin
val typeface = Typeface.createFromAsset(context.assets, "fonts/custom.ttf")
```

## ✅ That's It!

Just drag and drop your files into the appropriate folders!
