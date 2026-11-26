# 真实浏览器头捕获监听器：浏览器访问时记录原始请求（头序/UA/sec-* 组全真）
import socketserver, datetime
CAP = r"D:\冰蝎二开\免杀记录\流量层\真实浏览器头样本\capture_raw.txt"
PAGE = b"<html><body>audit<script>fetch('/xhr-api/getdata',{method:'POST',headers:{'Content-Type':'application/x-www-form-urlencoded; charset=UTF-8'},body:'d=audit-test'});fetch('/xhr-api/get.json',{method:'POST',headers:{'Content-Type':'application/json'},body:'{\"d\":\"audit\"}'});</script></body></html>"
class H(socketserver.BaseRequestHandler):
    def handle(self):
        try:
            data = self.request.recv(65536)
            with open(CAP, "ab") as f:
                f.write(("\n=== " + str(datetime.datetime.now()) + " from " + str(self.client_address[0]) + " ===\n").encode())
                f.write(data)
            if b"/xhr-api" in data.split(b"\r\n")[0]:
                body = b"ok"
                self.request.sendall(b"HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: 2\r\nConnection: close\r\n\r\n" + body)
            else:
                self.request.sendall(b"HTTP/1.1 200 OK\r\nContent-Type: text/html\r\nContent-Length: " + str(len(PAGE)).encode() + b"\r\nConnection: close\r\n\r\n" + PAGE)
        except Exception:
            pass
class S(socketserver.ThreadingTCPServer):
    allow_reuse_address = True
S(("127.0.0.1", 8099), H).serve_forever()
