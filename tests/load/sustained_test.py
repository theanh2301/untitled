import asyncio
import argparse
import json
import time
import math
from collections import Counter
from pathlib import Path

async def main(seconds, port):
    gate = asyncio.Event()
    deadline = 0.0
    async def worker():
        await gate.wait()
        results = []
        while time.perf_counter() < deadline:
            start = time.perf_counter()
            writer = None
            try:
                async with asyncio.timeout(30):
                    reader, writer = await asyncio.open_connection("127.0.0.1", port)
                    writer.write(b"GET /api/products?limit=20 HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n")
                    await writer.drain()
                    data = await reader.read()
                    status = data.split(b" ", 2)[1].decode() if data.startswith(b"HTTP/") else "invalid"
            except Exception as exc:
                status = type(exc).__name__
            finally:
                if writer:
                    writer.close()
            results.append((status, (time.perf_counter()-start)*1000))
        return results
    workers = [asyncio.create_task(worker()) for _ in range(1000)]
    await asyncio.sleep(0)
    start = time.perf_counter()
    deadline = start + seconds
    gate.set()
    results = [entry for group in await asyncio.gather(*workers) for entry in group]
    elapsed = time.perf_counter()-start
    good = sorted(ms for status, ms in results if status=="200")
    def pct(p):
        return round(good[math.ceil(len(good)*p)-1], 2) if good else None
    report = {"users":1000, "scheduled_seconds":seconds, "elapsed_seconds":round(elapsed,2),
              "requests":len(results), "statuses":dict(Counter(status for status,_ in results)),
              "success_rate":round(100*len(good)/len(results),2),
              "successful_rps":round(len(good)/elapsed,2), "latency_ms_success":{"p50":pct(.5),"p95":pct(.95),"p99":pct(.99)}}
    print(json.dumps(report,indent=2))
    Path(__file__).with_name(f"sustained-{seconds}s-result.json").write_text(json.dumps(report,indent=2),encoding="utf-8")

parser = argparse.ArgumentParser()
parser.add_argument("--seconds", type=int, default=15)
parser.add_argument("--port", type=int, default=18983)
args = parser.parse_args()
if not 1 <= args.seconds <= 600:
    parser.error("seconds must be between 1 and 600")
asyncio.run(main(args.seconds, args.port))
