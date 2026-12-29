"""Check the frozen 0.1.0 through 0.1.24 test binaries without installing them."""
import hashlib
import io
from pathlib import Path
from zipfile import ZipFile

root = Path(__file__).resolve().parents[1]
artifacts = root / "artifacts"
manifest = (root / "docs/APK-SHA256SUMS").read_bytes()
expected = {f"AuraWear-0.1.{i}.apk" for i in range(25)}
latest = "AuraWear-0.1.24.apk"
with ZipFile(artifacts / "AuraWear-APK-Archive-0.1.0-0.1.24.zip") as archive:
    if archive.read("APK-SHA256SUMS") != manifest:
        raise SystemExit("Embedded checksum list differs from docs/APK-SHA256SUMS")
    if len(archive.namelist()) != len(expected) + 1:
        raise SystemExit("Unexpected archive entry count")
    for line in manifest.decode().splitlines():
        digest, name = line.split()
        expected.remove(name)
        data = archive.read(name)
        if hashlib.sha256(data).hexdigest() != digest:
            raise SystemExit(f"Checksum mismatch for {name}")
        with ZipFile(io.BytesIO(data)) as apk:
            if apk.testzip() or not {"AndroidManifest.xml", "classes.dex"} <= set(apk.namelist()):
                raise SystemExit(f"Invalid APK contents for {name}")
        if name == latest and data != (artifacts / name).read_bytes():
            raise SystemExit("Standalone APK differs from archived build")
    if expected:
        raise SystemExit(f"Missing checksums for {sorted(expected)}")
print("All 25 APK checksums and the standalone 0.1.24 build match")
