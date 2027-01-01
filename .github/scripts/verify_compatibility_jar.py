"""Verify packaged metadata, not the source template, on both CI profiles."""
import pathlib
import sys
import tomllib
import zipfile

directory = pathlib.Path(sys.argv[1])
jars = [p for p in directory.glob("*.jar")
        if not p.name.endswith(("-sources.jar", "-javadoc.jar", "-dev.jar"))]
if len(jars) != 1:
    raise SystemExit(f"Expected exactly one distributable JAR in {directory}: {jars}")
with zipfile.ZipFile(jars[0]) as jar:
    metadata = tomllib.loads(jar.read("META-INF/mods.toml").decode("utf-8"))
    manifest = jar.read("META-INF/MANIFEST.MF").decode("utf-8")
    dependencies = {dep["modId"]: dep for dep in metadata["dependencies"]["silenttinkers"]}
    expected = {
        "minecraft": "[1.20.1]",
        "forge": "[47.4.0,)",
        "mantle": "[1.11.79,)",
        "tconstruct": "[3.10.2.92,)",
        "silentgear": "[3.6.7,)",
        "silentlib": "[8,)",
    }
    for mod, version_range in expected.items():
        dep = dependencies[mod]
        assert dep["mandatory"] is True, f"{mod} must remain mandatory"
        assert dep["versionRange"] == version_range, (mod, dep["versionRange"])
    assert "MixinConfigs: silenttinkers.mixins.json" in manifest
    for entry in (
        "silenttinkers.mixins.json",
        "com/anthonyahellman/silenttinkers/modifier/CompositeAlloyModifier.class",
        "com/anthonyahellman/silenttinkers/odm/grapple/GrappleState.class",
        "com/anthonyahellman/silenttinkers/odm/item/OdmMekanismSteam.class",
        "com/anthonyahellman/silenttinkers/mixin/FireproofItemEntityMixin.class",
        "data/silenttinkers/recipes/composite_hammer_head_casting.json",
    ):
        assert entry in jar.namelist(), f"Missing {entry}"
print(f"Verified stock ATM9 dependency floors and integrated ODM content: {jars[0].name}")
