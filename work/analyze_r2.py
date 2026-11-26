import sys, base64, binascii, math, collections, urllib.parse, re

sys.stdout.reconfigure(encoding='utf-8', errors='replace')

B64SET = set("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=")
HEXSET = set("0123456789abcdefABCDEF")

def ent(b):
    if not b:
        return 0.0
    c = collections.Counter(b)
    n = len(b)
    return -sum(v / n * math.log2(v / n) for v in c.values())

def prat(b):
    return sum(1 for x in b if 32 <= x < 127) / max(len(b), 1)

def split_body(blob):
    # blob = bytes of one side; body = after first blank line (\r\n\r\n or \n\n)
    for sep in (b'\r\n\r\n', b'\n\n'):
        i = blob.find(sep)
        if i != -1:
            return blob[:i], blob[i + len(sep):]
    return blob, b''

def layered(tag, body):
    cur = body
    for layer in range(6):
        b16 = len(cur) % 16
        head = cur[:36]
        try:
            hs = head.decode('utf-8')
        except Exception:
            hs = head.hex()
        print(f"  {tag} L{layer}: len={len(cur)} mod16={b16} printable={prat(cur):.2f} entropy={ent(cur):.2f} head={hs!r}")
        s = cur.strip()
        moved = False
        if s and len(s) % 4 == 0 and all(chr(c) in B64SET for c in s):
            try:
                nxt = base64.b64decode(s, validate=True)
                if nxt:
                    cur = nxt
                    moved = True
            except Exception:
                pass
        if not moved and s and len(s) % 2 == 0 and all(chr(c) in HEXSET for c in s):
            try:
                cur = binascii.unhexlify(s)
                moved = True
            except Exception:
                pass
        if not moved:
            break

def min_period(s):
    for p in range(1, len(s) // 2 + 1):
        if len(s) % p == 0 and s[:p] * (len(s) // p) == s:
            return p
    return None

for path in sys.argv[1:]:
    raw = open(path, 'rb').read()
    req, _, resp = raw.partition(b'===== RESPONSE =====')
    print('=' * 110)
    print(path)
    req_h, req_b = split_body(req)
    resp_h, resp_b = split_body(resp.lstrip(b'\r\n'))
    print(f"REQ body: {len(req_b)} bytes  hex={req_b.hex()}")
    m = re.search(rb'Content-Length:\s*(\d+)', req_h, re.I)
    if m:
        print(f"REQ declared Content-Length={m.group(1).decode()}  MATCH={str(len(req_b))==m.group(1).decode()}")
    print(f"RESP body: {len(resp_b)} bytes")
    m = re.search(rb'Content-Length:\s*(\d+)', resp_h, re.I)
    if m:
        print(f"RESP declared Content-Length={m.group(1).decode()}  MATCH={str(len(resp_b))==m.group(1).decode()}")
    print(f"RESP headers: {resp_h.decode('utf-8', errors='replace').strip()!r}")

    # request layered
    rb = req_b
    try:
        txt = rb.decode('ascii')
        if '%' in txt:
            unq = urllib.parse.unquote(txt)
            print(f"REQ url-decoded: {unq[:120]}")
            mp = re.match(r'^([A-Za-z_][A-Za-z0-9_]*)=(.*)$', unq, re.S)
            if mp:
                print(f"REQ param name = {mp.group(1)!r}, value chars={len(mp.group(2))}")
                layered('REQ', mp.group(2).encode())
            else:
                layered('REQ', unq.encode())
        else:
            layered('REQ', rb)
            p = min_period(txt)
            if p:
                print(f"REQ exact repeating period = {p} chars, {len(txt)//p} full repeats")
            else:
                blk = txt[:64]
                n = txt.count(blk)
                print(f"REQ first-64 block occurrences = {n}; remainder chars = {len(txt)-n*64}")
    except UnicodeDecodeError:
        print("REQ body is raw binary (not ascii)")
        # file is a text export: recover source bytes via latin-1 after utf-8 decode
        try:
            src = rb.decode('utf-8').encode('latin-1')
            print(f"REQ recovered source bytes: {len(src)} bytes hex={src.hex()}")
        except Exception as e:
            print(f"REQ source recovery failed: {e}")

    layered('RESP', resp_b)
