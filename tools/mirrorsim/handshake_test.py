"""Drives the AirPlay control handshake against a running Mirrora (via adb forward).

Checks GET /info, pair-setup, pair-verify (first step) and both FairPlay setup steps against the
reference vectors from java-airplay's tests. Usage: python3 handshake_test.py <localPort>
"""
import os
import socket
import sys

PORT = int(sys.argv[1])


def s8(values):
    return bytes(v & 0xFF for v in values)


FP1_REQ = s8([70, 80, 76, 89, 3, 1, 1, 0, 0, 0, 0, 4, 2, 0, 0, -69])
FP1_RESP = s8([70, 80, 76, 89, 3, 1, 2, 0, 0, 0, 0, -126, 2, 0, 15, -97, 63, -98, 10, 37, 33, -37, -33, 49, 42, -78, -65, -78, -98, -115, 35, 43, 99, 118, -88, -56, 24, 112, 29, 34, -82, -109, -40, 39, 55, -2, -81, -99, -76, -3, -12, 28, 45, -70, -99, 31, 73, -54, -86, -65, 101, -111, -84, 31, 123, -58, -9, -32, 102, 61, 33, -81, -32, 21, 101, -107, 62, -85, -127, -12, 24, -50, -19, 9, 90, -37, 124, 61, 14, 37, 73, 9, -89, -104, 49, -44, -100, 57, -126, -105, 52, 52, -6, -53, 66, -58, 58, 28, -39, 17, -90, -2, -108, 26, -118, 109, 74, 116, 59, 70, -61, -89, 100, -98, 68, -57, -119, 85, -28, -99, -127, 85, 0, -107, 73, -60, -30, -9, -93, -10, -43, -70])
FP2_REQ = s8([70, 80, 76, 89, 3, 1, 3, 0, 0, 0, 0, -104, 0, -113, 26, -100, -40, -92, -10, 52, 109, 20, 120, 6, -62, -67, -118, 75, -47, -71, -109, -45, -61, 106, -95, 1, 36, -104, -7, 78, -1, -13, 70, 123, -49, 27, 49, -104, 98, 92, -94, 69, -114, 62, -48, 30, -35, 53, -25, 41, 53, 125, -7, 75, -128, -51, 10, -50, 35, 84, -42, -116, -29, 127, 94, 24, -16, -49, -46, 109, 65, 103, 21, 63, -64, -76, 54, 35, 22, 111, 8, -58, 111, -45, 1, 56, 14, -80, -98, -97, -115, -24, 59, -46, -82, -57, -92, 1, -15, -5, -67, -13, 46, 10, -43, 81, -24, 121, 63, -25, -63, 25, 35, 51, -103, -91, 53, 76, -59, 67, 7, 30, -68, -50, -32, -84, -123, 34, -82, 27, -85, 51, -44, 65, -60, 120, -11, 99, -50, -3, 66, 117, -5, 85, 90, 58, -29, 58, -40, -71, -7, -108, -7, -75])
FP2_RESP = s8([70, 80, 76, 89, 3, 1, 4, 0, 0, 0, 0, 20, -60, 120, -11, 99, -50, -3, 66, 117, -5, 85, 90, 58, -29, 58, -40, -71, -7, -108, -7, -75])

sock = socket.create_connection(("127.0.0.1", PORT), timeout=10)
cseq = 0


def request(method, uri, body=b""):
    global cseq
    cseq += 1
    head = (f"{method} {uri} RTSP/1.0\r\nCSeq: {cseq}\r\nActive-Remote: 12345\r\n"
            f"Content-Type: application/octet-stream\r\nContent-Length: {len(body)}\r\n\r\n")
    sock.sendall(head.encode() + body)
    buf = b""
    while b"\r\n\r\n" not in buf:
        chunk = sock.recv(65536)
        if not chunk:
            raise ConnectionError("connection closed")
        buf += chunk
    header, rest = buf.split(b"\r\n\r\n", 1)
    length = 0
    for line in header.decode().split("\r\n"):
        if line.lower().startswith("content-length:"):
            length = int(line.split(":")[1])
    while len(rest) < length:
        rest += sock.recv(65536)
    return header.decode().split("\r\n")[0], rest[:length]


ok = True
status, body = request("GET", "/info")
print("GET /info            ->", status, f"{len(body)} bytes, bplist={body[:6] == b'bplist'}")
ok &= "200" in status and body[:6] == b"bplist"
status, body = request("POST", "/pair-setup", os.urandom(32))
print("POST /pair-setup     ->", status, f"ed25519 key {len(body)} bytes")
ok &= "200" in status and len(body) == 32
status, body = request("POST", "/pair-verify", b"\x01\x00\x00\x00" + os.urandom(64))
print("POST /pair-verify(1) ->", status, f"curve25519 key + signature {len(body)} bytes")
ok &= "200" in status and len(body) == 96
status, body = request("POST", "/fp-setup", FP1_REQ)
print("POST /fp-setup (1)   ->", status, "matches reference:", body == FP1_RESP)
ok &= body == FP1_RESP
status, body = request("POST", "/fp-setup", FP2_REQ)
print("POST /fp-setup (2)   ->", status, "matches reference:", body == FP2_RESP)
ok &= body == FP2_RESP
print("ALL OK" if ok else "FAILURES")
sys.exit(0 if ok else 1)
