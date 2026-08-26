"""End-to-end drop test against a dev server, driven over rcon.

Usage: python3 scripts/drop_test.py <node>
  node  Stonecutter project name, e.g. 26.2.x or 1.20.1

Prepares run/<node> (eula, rcon on port 25575, non_player_breaks=APPLY_RULES since rcon has no
player entity), boots the dev server, runs the matrix over rcon and stops the server.
Item syntax and block ids follow the node's Minecraft version.
"""
import json, os, re, socket, struct, subprocess, sys, time

node = sys.argv[1]
mc = tuple(int(part) for part in node.removesuffix(".x").split("."))
run_dir = os.path.join("run", node)
log_path = os.path.join(run_dir, "drop_test.log")

os.makedirs(os.path.join(run_dir, "config"), exist_ok=True)
props = os.path.join(run_dir, "server.properties")
text = open(props).read() if os.path.exists(props) else ""
for key, value in {"enable-rcon": "true", "rcon.password": "harvest", "rcon.port": "25575", "online-mode": "false", "view-distance": "4"}.items():
    pattern = rf"^{re.escape(key)}=.*$"
    text = re.sub(pattern, f"{key}={value}", text, flags=re.M) if re.search(pattern, text, re.M) else text + f"\n{key}={value}"
open(props, "w").write(text.strip() + "\n")
open(os.path.join(run_dir, "eula.txt"), "w").write("eula=true\n")
config_path = os.path.join(run_dir, "config", "shut-up-grass.json")
config = json.load(open(config_path)) if os.path.exists(config_path) else {}
config["non_player_breaks"] = "APPLY_RULES"
json.dump(config, open(config_path, "w"), indent=2)


def rcon():
    sock = socket.create_connection(("127.0.0.1", 25575), timeout=15)

    def send(kind, payload):
        data = struct.pack("<ii", 7, kind) + payload.encode() + b"\x00\x00"
        sock.sendall(struct.pack("<i", len(data)) + data)
        length = struct.unpack("<i", sock.recv(4))[0]
        buf = b""
        while len(buf) < length:
            buf += sock.recv(length - len(buf))
        return struct.unpack("<ii", buf[:8])[0], buf[8:-2].decode(errors="replace")

    request_id, _ = send(3, "harvest")
    assert request_id != -1, "rcon auth failed"
    return lambda command: send(2, command)[1]


if mc < (1, 20, 5):
    silk = 'minecraft:iron_pickaxe{Enchantments:[{id:"minecraft:silk_touch",lvl:1s}]}'
elif mc < (1, 21, 5):
    silk = 'minecraft:iron_pickaxe[enchantments={levels:{"minecraft:silk_touch":1}}]'
else:
    silk = 'minecraft:iron_pickaxe[enchantments={"minecraft:silk_touch":1}]'
grass = "minecraft:grass" if mc < (1, 20, 3) else "minecraft:short_grass"
cases = [
    ("dirt (unruled), hand", "minecraft:dirt", ""),
    ("poppy, hand", "minecraft:poppy", ""),
    ("poppy, wooden hoe", "minecraft:poppy", "minecraft:wooden_hoe"),
    ("poppy, shears", "minecraft:poppy", "minecraft:shears"),
    ("poppy, silk pickaxe", "minecraft:poppy", silk),
    ("poppy, plain pickaxe", "minecraft:poppy", "minecraft:iron_pickaxe"),
    ("oak leaves, shears", "minecraft:oak_leaves[persistent=true]", "minecraft:shears"),
    ("oak leaves, silk pickaxe", "minecraft:oak_leaves[persistent=true]", silk),
    ("oak sapling, hand", "minecraft:oak_sapling", ""),
    ("oak sapling, hoe", "minecraft:oak_sapling", "minecraft:diamond_hoe"),
    ("wheat age 7, hand", "minecraft:wheat[age=7]", ""),
    ("wheat age 7, hoe", "minecraft:wheat[age=7]", "minecraft:iron_hoe"),
    ("nether wart age 3, hand", "minecraft:nether_wart[age=3]", ""),
    ("nether wart age 3, hoe", "minecraft:nether_wart[age=3]", "minecraft:iron_hoe"),
    ("grass, hand", grass, ""),
    ("grass, shears", grass, "minecraft:shears"),
    ("poppy, armor stand as breaker", "minecraft:poppy", "@armorstand"),
]
if mc >= (1, 21, 5):
    cases += [
        ("leaf litter, hand", "minecraft:leaf_litter", ""),
        ("leaf litter, hoe", "minecraft:leaf_litter", "minecraft:iron_hoe"),
        ("leaf litter, shears", "minecraft:leaf_litter", "minecraft:shears"),
        ("short dry grass, hand", "minecraft:short_dry_grass", ""),
        ("short dry grass, shears", "minecraft:short_dry_grass", "minecraft:shears"),
        ("bush, hand", "minecraft:bush", ""),
        ("bush, hoe", "minecraft:bush", "minecraft:iron_hoe"),
    ]

server = subprocess.Popen(["./gradlew", f":{node}:runServer", "--console=plain"], stdout=open(log_path, "w"), stderr=subprocess.STDOUT)
for _ in range(90):
    time.sleep(3)
    log = open(log_path).read()
    if "Done (" in log or "FAILURE" in log or "Exception in thread" in log:
        break
if "Done (" not in log:
    print("server did not start, see", log_path)
    server.kill()
    sys.exit(1)
time.sleep(2)

cmd = rcon()
cmd("forceload add 0 0")
cmd("summon minecraft:armor_stand 0 203 0 {NoGravity:1b}")
for _ in range(20):
    if "passed" in cmd("execute if entity @e[type=armor_stand]"):
        break
    time.sleep(0.5)
for name, block, tool in cases:
    cmd("kill @e[type=item]")
    cmd(f"setblock 0 200 0 {block}")
    if tool == "@armorstand":
        result = cmd("execute as @e[type=armor_stand,limit=1] run loot spawn 0 201 0 mine 0 200 0")
    else:
        result = cmd(f"loot spawn 0 201 0 mine 0 200 0 {tool}".rstrip())
    print(f"{name:34s} | {result.strip()}")
config["non_player_breaks"] = "VANILLA"
json.dump(config, open(config_path, "w"), indent=2)
cmd("reload")
time.sleep(2)
cmd("kill @e[type=item]")
cmd("setblock 0 200 0 minecraft:poppy")
print(f"{'after /reload to VANILLA, poppy, hand':34s} | {cmd('loot spawn 0 201 0 mine 0 200 0').strip()}")
cmd("kill @e[type=item]")
cmd("kill @e[type=armor_stand]")
cmd("setblock 0 200 0 minecraft:air")
cmd("forceload remove all")
cmd("stop")
try:
    server.wait(timeout=90)
except subprocess.TimeoutExpired:
    server.kill()
