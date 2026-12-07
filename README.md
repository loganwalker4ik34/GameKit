# GameKit (Fabric client mod)

Build on GitHub: push this folder to a repository, open Actions -> build -> Run workflow
(Minecraft version defaults to 1.21.11). The jar appears under the run's Artifacts as gamekit-jar.
The workflow looks up the matching Yarn, Loader, Fabric API and Loom versions itself (script is inside build.yml).

In game: Right Shift opens the menu. Left click = toggle module, right click = settings and key bind.
Config: config/gamekit.json.

If compilation fails on a renamed method, look first in Compat.java (written for the 1.21.9+ API shape),
then in the mixin targets ("hasOutline", "attackEntity").
Skin: src/main/resources/assets/gamekit/skin.png (1024x1024), replaces only your own skin, only on your screen.
