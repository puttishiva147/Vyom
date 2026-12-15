from pathlib import Path
import base64, io, zipfile

root = Path("Vyom")
splash = root / "app/src/main/java/com/shiva/vyom/ui/Splash.kt"
overlays = root / "app/src/main/java/com/shiva/vyom/ui/Overlays.kt"
drawable = root / "app/src/main/res/drawable/stg_primary_monogram.xml"

vector = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="400dp"
    android:height="240dp"
    android:viewportWidth="400"
    android:viewportHeight="240">
    <path android:fillColor="#090909" android:pathData="M0,0h400v240h-400z" />
    <group android:translateX="55" android:translateY="60">
        <group android:translateX="13">
            <path android:fillColor="@android:color/transparent" android:strokeColor="#C5C5C5" android:strokeWidth="14" android:strokeLineJoin="miter" android:strokeLineCap="butt" android:pathData="M20,100H70V60H20V20H170" />
            <path android:fillColor="@android:color/transparent" android:strokeColor="#C5C5C5" android:strokeWidth="14" android:strokeLineJoin="miter" android:strokeLineCap="butt" android:pathData="M251,20H191V100H251V60H221" />
            <path android:fillColor="@android:color/transparent" android:strokeColor="#C9A96E" android:strokeWidth="14" android:strokeLineJoin="miter" android:strokeLineCap="butt" android:pathData="M120,35V107" />
        </group>
    </group>
</vector>
"""
drawable.parent.mkdir(parents=True, exist_ok=True)
drawable.write_text(vector)

s = splash.read_text()
if "import com.shiva.vyom.R" not in s:\n    s = s.replace("package com.shiva.vyom.ui" + chr(10), "package com.shiva.vyom.ui" + chr(10) + chr(10) + "import com.shiva.vyom.R" + chr(10))
if "R.drawable.stg_primary_monogram" not in s:
    s = s.replace("import androidx.compose.foundation.Canvas\n", "import androidx.compose.foundation.Canvas\nimport androidx.compose.foundation.Image\n")
    s = s.replace("import androidx.compose.ui.graphics.graphicsLayer\n", "import androidx.compose.ui.graphics.graphicsLayer\nimport androidx.compose.ui.res.painterResource\n")
    anchor = """                modifier = Modifier.graphicsLayer { alpha = tag.value }
            )
"""
    insert = anchor + """            Spacer(Modifier.height(10.dp))
            Text("by", color = Vx.Dim, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Image(
                painter = painterResource(R.drawable.stg_primary_monogram),
                contentDescription = "Shiva Technologies Group",
                modifier = Modifier.size(112.dp, 67.dp)
            )
"""
    if anchor not in s:
        raise SystemExit("Splash tagline anchor not found")
    s = s.replace(anchor, insert, 1)
    splash.write_text(s)

o = overlays.read_text()
if "import com.shiva.vyom.R" not in o:\n    o = o.replace("package com.shiva.vyom.ui" + chr(10), "package com.shiva.vyom.ui" + chr(10) + chr(10) + "import com.shiva.vyom.R" + chr(10))
if "import androidx.compose.foundation.layout.size" not in o:
    o = o.replace("import androidx.compose.foundation.layout.padding" + chr(10), "import androidx.compose.foundation.layout.padding" + chr(10) + "import androidx.compose.foundation.layout.size" + chr(10))
if "R.drawable.stg_primary_monogram" not in o:
    o = o.replace("import androidx.compose.foundation.ExperimentalFoundationApi\n", "import androidx.compose.foundation.ExperimentalFoundationApi\nimport androidx.compose.foundation.Image\n")
    o = o.replace("import androidx.compose.ui.platform.LocalContext\n", "import androidx.compose.ui.platform.LocalContext\nimport androidx.compose.ui.res.painterResource\n")
    o = o.replace("import androidx.compose.foundation.layout.padding\\n", "import androidx.compose.foundation.layout.padding\\nimport androidx.compose.foundation.layout.size\\n")
    anchor = """                Button(onClick = { state.settingsOpen = false }, modifier = Modifier.fillMaxWidth()) { Text("Done") }
"""
    insert = anchor + """                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("by", color = Vx.Dim, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Image(
                        painter = painterResource(R.drawable.stg_primary_monogram),
                        contentDescription = "Shiva Technologies Group",
                        modifier = Modifier.padding(start = 8.dp).size(76.dp, 46.dp)
                    )
                }
"""
    if anchor not in o:
        raise SystemExit("Settings footer anchor not found")
    o = o.replace(anchor, insert, 1)
    overlays.write_text(o)

# Persist all source/resource changes into the base64 source bundle used by CI.
bundle = Path("Vyom-final.zip")
with zipfile.ZipFile(bundle, "r") as src:
    entries = [(info, src.read(info.filename) if not info.is_dir() else b"") for info in src.infolist()]
changes = {
    "Vyom/app/src/main/java/com/shiva/vyom/ui/Splash.kt": splash.read_bytes(),
    "Vyom/app/src/main/java/com/shiva/vyom/ui/Overlays.kt": overlays.read_bytes(),
    "Vyom/app/src/main/res/drawable/stg_primary_monogram.xml": drawable.read_bytes(),
}
out = io.BytesIO()
with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as dst:
    existing = set()
    for info, data in entries:
        if info.filename in changes:
            data = changes[info.filename]
            existing.add(info.filename)
        dst.writestr(info, data)
    for name, data in changes.items():
        if name not in existing:
            dst.writestr(name, data)
Path("vyom-bundle.txt").write_text(base64.b64encode(out.getvalue()).decode("ascii") + "\n")
print("Applied original STG monogram to VYOM splash and Settings footer; preserved the original mark geometry and colours.")
